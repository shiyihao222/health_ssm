package com.syh.controller;

import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.Message;
import com.syh.service.DoctorService;
import com.syh.service.MessageService;
import com.syh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Map;

/**
 * 问答记录管理控制器（管理员端）。
 * 参照健康信息管理、运动记录管理、健康评估管理的实现方式：
 * 查询用 GET + 路径参数，修改用 PUT，删除用 DELETE。
 */
@Controller
@RequestMapping("/mes")
public class MessageController {

    // 每页显示 5 条
    private static final int PAGE_SIZE = 5;

    // 与数据库 message 表 ask/reply 字段的 varchar(100) 对应
    private static final int MAX_TEXT_LENGTH = 100;

    @Autowired
    private MessageService messageService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private UserService userService;

    /**
     * 分页查询问答记录（不带筛选条件）。
     */
    @GetMapping("/getMessagePage/{pageNum}.do")
    public String getMessagePage(@PathVariable Integer pageNum, Model model) {
        return loadList(pageNum, null, model);
    }

    /**
     * 分页查询问答记录（带筛选条件）。
     * keyword 对用户姓名或医生姓名做模糊匹配。
     */
    @GetMapping("/getMessagePage/{pageNum}/{keyword}.do")
    public String getMessagePageByKeyword(@PathVariable Integer pageNum,
                                          @PathVariable String keyword,
                                          Model model) {
        return loadList(pageNum, keyword, model);
    }

    // 分页查询公共处理：查询数据、回显筛选条件
    private String loadList(Integer pageNum, String keyword, Model model) {
        // 调：调用分页业务，把筛选条件传给业务层
        PageInfo<Message> page = messageService.getMessagePage(pageNum, PAGE_SIZE, keyword);
        // 存：把客户端要展示的数据保存到模型当中
        model.addAttribute("page", page);
        // 回显筛选条件
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        // 添加模态框的用户、医生下拉由服务端先渲染，避免第一次打开时 AJAX 还没返回
        model.addAttribute("userList", userService.getAllUser());
        model.addAttribute("doctorList", doctorService.getAllDoctor());
        // 转：跳转页面
        return "aMes_list";
    }

    /**
     * 根据id查询问答记录，跳转到回复/编辑回复页面。
     * pageNum 是列表当前页码，提交后用它回到原页。
     */
    @GetMapping("/getMessageById/{id}/{pageNum}.do")
    public String getMessageById(@PathVariable Integer id,
                                 @PathVariable Integer pageNum,
                                 Model model) {
        return loadEdit(id, pageNum, null, model);
    }

    // 带筛选条件跳编辑页，提交后回到带条件的列表
    @GetMapping("/getMessageById/{id}/{pageNum}/{keyword}.do")
    public String getMessageByIdWithKeyword(@PathVariable Integer id,
                                            @PathVariable Integer pageNum,
                                            @PathVariable String keyword,
                                            Model model) {
        return loadEdit(id, pageNum, keyword, model);
    }

    private String loadEdit(Integer id, Integer pageNum, String keyword, Model model) {
        Message message = messageService.getMessageById(id);
        if (message == null) {
            return "redirect:" + listUrl(pageNum, keyword);
        }
        model.addAttribute("mes", message);
        model.addAttribute("pageNum", pageNum);
        // 回显筛选条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        // 回复医生、用户下拉列表
        model.addAttribute("doctorList", doctorService.getAllDoctor());
        model.addAttribute("userList", userService.getAllUser());
        return "aMes_edit";
    }

    /**
     * 接收编辑/修改问答记录请求。
     * 表单本身是 POST，通过 hidden 的 _method=put 由 HiddenHttpMethodFilter 转成 PUT，
     * 所以这里用 @PutMapping 接收；参数用 Map 接收，便于按是否回复分别校验并解析时间字符串。
     */
    @PutMapping("/updateMessage/{pageNum}.do")
    public String updateMessage(@RequestParam Map<String, String> params,
                                @PathVariable Integer pageNum,
                                RedirectAttributes redirectAttributes) {
        return doUpdate(params, pageNum, null, redirectAttributes);
    }

    // 带筛选条件的编辑提交
    @PutMapping("/updateMessage/{pageNum}/{keyword}.do")
    public String updateMessageWithKeyword(@RequestParam Map<String, String> params,
                                           @PathVariable Integer pageNum,
                                           @PathVariable String keyword,
                                           RedirectAttributes redirectAttributes) {
        return doUpdate(params, pageNum, keyword, redirectAttributes);
    }

    private String doUpdate(Map<String, String> params, Integer pageNum, String keyword,
                            RedirectAttributes redirectAttributes) {
        // 业务判断：必须能确定要修改哪条问答记录
        Integer idValue = parseInteger(params.get("id"));
        if (idValue == null || idValue <= 0) {
            redirectAttributes.addFlashAttribute("msg", "问答记录id不能为空");
            return "redirect:" + listUrl(pageNum, keyword);
        }
        Message old = messageService.getMessageById(idValue);
        if (old == null) {
            redirectAttributes.addFlashAttribute("msg", "问答记录不存在");
            return "redirect:" + listUrl(pageNum, keyword);
        }

        // 编辑页字段名：用户下拉 user.uid、提问时间 addtime、是否回复 isreply、医生下拉 doctor.d_id
        String uid = params.get("user.uid");
        String addtime = params.get("addtime");
        String isreply = params.get("isreply");
        String dId = params.get("doctor.d_id");
        String reply = params.get("reply");
        String updatetime = params.get("updatetime");

        String error = null;
        if (isBlank(addtime)) {
            error = "请选择提问时间";
        } else if (parseDateTime(addtime) == null) {
            error = "提问时间格式不正确";
        }
        if (error == null) {
            if (isBlank(isreply)) {
                error = "请选择是否回复";
            } else if (!"0".equals(isreply.trim()) && !"1".equals(isreply.trim())) {
                error = "是否回复只能是已回复或未回复";
            }
        }
        if (error == null) {
            error = validateUser(uid);
        }
        if (error == null && "1".equals(isreply.trim())) {
            // 已回复：医生、回复内容、回复时间必填，格式/长度沿用添加时的校验
            if (isBlank(dId) || isBlank(reply) || isBlank(updatetime)) {
                error = "已回复时医生、回复内容和回复时间不能为空！";
            } else {
                error = validate(dId, reply);
                if (error == null && parseDateTime(updatetime) == null) {
                    error = "回复时间格式不正确";
                }
            }
        }
        // 校验失败不能直接 forward JSP：当前请求是 PUT，JSP 只接受 GET/POST，
        // 所以用重定向回编辑页（GET），通过 flash 属性带提示消息。
        if (error != null) {
            redirectAttributes.addFlashAttribute("msg", error);
            return "redirect:" + editUrl(idValue, pageNum, keyword);
        }

        Message message = new Message();
        message.setId(idValue);
        message.setUid(Integer.valueOf(uid.trim()));
        message.setAddtime(parseDateTime(addtime));
        if ("1".equals(isreply.trim())) {
            message.setIsreply(1);
            message.setD_id(Integer.valueOf(dId.trim()));
            message.setReply(reply.trim());
            message.setUpdatetime(parseDateTime(updatetime));
        } else {
            // 未回复：业务层会把医生、回复内容、回复时间统一存空
            message.setIsreply(0);
        }
        boolean flag = messageService.updateMessage(message);
        if (!flag) {
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(idValue, pageNum, keyword);
        }
        // 转：回到原来的那一页，并保留筛选条件
        return "redirect:" + listUrl(pageNum, keyword);
    }

    /**
     * 删除问答记录（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 默认发 POST，这里通过 _method=DELETE 由 HiddenHttpMethodFilter
     * 转成 DELETE，所以用 @DeleteMapping 接收。
     */
    @DeleteMapping(value = "/delMessage.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delMessage(@RequestParam("id") Integer id) {
        JSONObject result = new JSONObject();
        // 调：调用删除的业务
        boolean success = messageService.delMessage(id);
        result.put("success", success);
        result.put("msg", success ? "删除成功" : "删除失败，该记录不存在");
        return result.toJSONString();
    }

    /**
     * 接收“添加问答记录”模态框的 AJAX 提问录入请求。
     * 表单参数通过 @RequestParam Map 接收，返回 JSON 给页面判断成功/失败。
     */
    @PostMapping(value = "/addMessage.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addMessage(@RequestParam Map<String, String> params) {
        JSONObject result = new JSONObject();

        String uid = params.get("uid");
        String ask = params.get("ask");
        String addtime = params.get("addtime");
        String isreply = params.get("isreply");
        String dId = params.get("d_id");
        String reply = params.get("reply");
        String updatetime = params.get("updatetime");

        // 业务判断：非空 + 用户存在 + 问题描述长度 + 时间格式；已回复时再校验医生和回复
        String error = null;
        if (isBlank(uid) || isBlank(ask) || isBlank(addtime) || isBlank(isreply)) {
            error = "所有数据不能为空，请填写完整！";
        } else if (!"0".equals(isreply.trim()) && !"1".equals(isreply.trim())) {
            error = "是否回复只能是已回复或未回复";
        } else {
            error = validateUser(uid);
            if (error == null && ask.trim().length() > MAX_TEXT_LENGTH) {
                error = "问题描述不能超过 " + MAX_TEXT_LENGTH + " 个字";
            }
            if (error == null && parseDateTime(addtime) == null) {
                error = "提问时间格式不正确";
            }
            if (error == null && "1".equals(isreply.trim())) {
                // 已回复：医生、回复内容校验沿用回复校验逻辑，回复时间必须填写且格式正确
                if (isBlank(dId) || isBlank(reply) || isBlank(updatetime)) {
                    error = "已回复时医生、回复内容和回复时间不能为空！";
                } else {
                    error = validate(dId, reply);
                    if (error == null && parseDateTime(updatetime) == null) {
                        error = "回复时间格式不正确";
                    }
                }
            }
        }
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        Message message = new Message();
        message.setUid(Integer.valueOf(uid.trim()));
        message.setAsk(ask.trim());
        message.setAddtime(parseDateTime(addtime));
        if ("1".equals(isreply.trim())) {
            message.setIsreply(1);
            message.setD_id(Integer.valueOf(dId.trim()));
            message.setReply(reply.trim());
            message.setUpdatetime(parseDateTime(updatetime));
        } else {
            // 未回复：医生、回复内容、回复时间存空
            message.setIsreply(0);
        }

        boolean success = messageService.addMessage(message);
        result.put("success", success);
        result.put("msg", success ? "添加成功" : "添加失败，请稍后重试");
        return result.toJSONString();
    }

    /**
     * 把字符串解析成整数，为空或格式不正确返回 null。
     */
    private Integer parseInteger(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 解析页面日期时间控件的值（datetime-local 提交格式 yyyy-MM-ddTHH:mm[:ss]），
     * 兼容带空格的 yyyy-MM-dd HH:mm[:ss]，解析失败返回 null。
     */
    private Date parseDateTime(String value) {
        if (isBlank(value)) {
            return null;
        }
        String text = value.trim().replace('T', ' ');
        DateTimeFormatter[] formatters = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        };
        for (DateTimeFormatter formatter : formatters) {
            try {
                return Timestamp.valueOf(LocalDateTime.parse(text, formatter));
            } catch (DateTimeParseException ignored) {
                // 继续尝试下一个格式
            }
        }
        return null;
    }

    /**
     * 校验用户选择：必选、正整数且真实存在。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validateUser(String uid) {
        if (isBlank(uid)) {
            return "请选择用户";
        }
        int uidValue;
        try {
            uidValue = Integer.parseInt(uid.trim());
        } catch (NumberFormatException e) {
            return "用户编号必须是正整数";
        }
        if (uidValue <= 0) {
            return "用户编号必须是正整数";
        }
        // 用户编号必须真实存在
        if (userService.getUserById((long) uidValue) == null) {
            return "用户不存在，请重新选择用户";
        }
        return null;
    }

    /**
     * 校验回复数据：医生必选且存在 + 回复内容非空且不超过 100 字。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validate(String dId, String reply) {
        if (isBlank(dId)) {
            return "请选择回复医生";
        }
        int dIdValue;
        try {
            dIdValue = Integer.parseInt(dId.trim());
        } catch (NumberFormatException e) {
            return "医生编号必须是正整数";
        }
        if (dIdValue <= 0) {
            return "医生编号必须是正整数";
        }
        // 医生编号必须真实存在
        if (doctorService.getDoctorById(dIdValue) == null) {
            return "医生不存在，请重新选择医生";
        }
        if (isBlank(reply)) {
            return "请输入回复内容";
        }
        if (reply.trim().length() > MAX_TEXT_LENGTH) {
            return "回复内容不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        return null;
    }

    // 列表地址：无筛选条件时不拼接 keyword 路径
    private String listUrl(Integer pageNum, String keyword) {
        return "/mes/getMessagePage/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 编辑页地址：同样保留筛选条件
    private String editUrl(Integer id, Integer pageNum, String keyword) {
        return "/mes/getMessageById/" + id + "/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 把筛选条件编码成路径片段（中文需要 URL 编码，空格用 %20 而不是 +）
    private String pathKeyword(String keyword) {
        if (isBlank(keyword)) {
            return "";
        }
        try {
            return "/" + URLEncoder.encode(keyword.trim(), "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    // 判断字符串是否为空（null 或只有空白字符）
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
