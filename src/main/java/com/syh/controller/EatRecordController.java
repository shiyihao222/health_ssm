package com.syh.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.EatRecord;
import com.syh.pojo.User;
import com.syh.service.AIDiagnosisService;
import com.syh.service.EatRecordService;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 饮食记录管理控制器。
 * 参照 JkXinXiController 的实现方式：
 * 查询用 GET + 路径参数，修改用 PUT，删除用 DELETE，添加用 POST 返回 JSON。
 */
@Controller
@RequestMapping("/eat")
public class EatRecordController {

    // 每页显示 5 条
    private static final int PAGE_SIZE = 5;

    // 与数据库 eat_record 表 breakfast/lunch/dinner 的 varchar(200) 对应
    private static final int MAX_TEXT_LENGTH = 200;

    @Autowired
    private EatRecordService eatRecordService;

    @Autowired
    private UserService userService;

    // AI 诊断业务：饮食记录的AI饮食健康分析
    @Autowired
    private AIDiagnosisService aiDiagnosisService;

    /**
     * 分页查询饮食记录（不带筛选条件）。
     */
    @GetMapping("/getEatRecordPage/{pageNum}.do")
    public String getEatRecordPage(@PathVariable Integer pageNum, Model model) {
        return loadList(pageNum, null, model);
    }

    /**
     * 分页查询饮食记录（带筛选条件）。
     * keyword 可以是用户姓名（模糊匹配）或用户编号（精确匹配）。
     */
    @GetMapping("/getEatRecordPage/{pageNum}/{keyword}.do")
    public String getEatRecordPageByKeyword(@PathVariable Integer pageNum,
                                            @PathVariable String keyword,
                                            Model model) {
        return loadList(pageNum, keyword, model);
    }

    // 分页查询公共处理：查询数据、回显筛选条件、准备添加模态框的用户下拉
    private String loadList(Integer pageNum, String keyword, Model model) {
        // 调：调用分页业务，把筛选条件传给业务层
        PageInfo<EatRecord> page = eatRecordService.getEatRecordPage(pageNum, PAGE_SIZE, keyword);
        // 存：把客户端要展示的数据保存到模型当中
        model.addAttribute("page", page);
        // 回显筛选条件
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        // 添加模态框的用户下拉先由服务端渲染，避免第一次打开时 AJAX 还没返回
        model.addAttribute("userList", userService.getAllUser());
        // 转：跳转页面
        return "aEat_list";
    }

    /**
     * 根据id查询饮食记录，跳转到编辑页面。
     * pageNum 是列表当前页码，编辑完成后用它回到原页。
     */
    @GetMapping("/getEatRecordById/{id}/{pageNum}.do")
    public String getEatRecordById(@PathVariable Integer id,
                                   @PathVariable Integer pageNum,
                                   Model model) {
        return loadEdit(id, pageNum, null, model);
    }

    // 带筛选条件跳编辑页，编辑完成后回到带条件的列表
    @GetMapping("/getEatRecordById/{id}/{pageNum}/{keyword}.do")
    public String getEatRecordByIdWithKeyword(@PathVariable Integer id,
                                              @PathVariable Integer pageNum,
                                              @PathVariable String keyword,
                                              Model model) {
        return loadEdit(id, pageNum, keyword, model);
    }

    private String loadEdit(Integer id, Integer pageNum, String keyword, Model model) {
        EatRecord eat = eatRecordService.getEatRecordWithUser(id);
        if (eat == null) {
            return "redirect:" + listUrl(pageNum, keyword);
        }
        model.addAttribute("eat", eat);
        model.addAttribute("pageNum", pageNum);
        // 编辑页的用户下拉选项（服务端渲染，当前用户默认选中）
        model.addAttribute("userList", userService.getAllUser());
        // 回显筛选条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "aEat_edit";
    }

    /**
     * 接收编辑请求。
     * 表单本身是 POST，通过 hidden 的 _method=put 由 HiddenHttpMethodFilter 转成 PUT，
     * 所以这里用 @PutMapping 接收。
     */
    @PutMapping("/updateEatRecord/{pageNum}.do")
    public String updateEatRecord(EatRecord eat,
                                  @PathVariable Integer pageNum,
                                  RedirectAttributes redirectAttributes) {
        return doUpdate(eat, pageNum, null, redirectAttributes);
    }

    // 带筛选条件的编辑提交
    @PutMapping("/updateEatRecord/{pageNum}/{keyword}.do")
    public String updateEatRecordWithKeyword(EatRecord eat,
                                             @PathVariable Integer pageNum,
                                             @PathVariable String keyword,
                                             RedirectAttributes redirectAttributes) {
        return doUpdate(eat, pageNum, keyword, redirectAttributes);
    }

    private String doUpdate(EatRecord eat, Integer pageNum, String keyword,
                            RedirectAttributes redirectAttributes) {
        // 业务判断：必须能确定要修改哪条记录
        if (eat == null || eat.getId() == null) {
            redirectAttributes.addFlashAttribute("msg", "饮食记录id不能为空");
            return "redirect:" + listUrl(pageNum, keyword);
        }

        // 编辑页的用户姓名是只读的，表单里没有用户编号，
        // 这里沿用数据库里原来的用户，避免把 uid 改成 null
        if (eat.getUid() == null) {
            EatRecord old = eatRecordService.getEatRecordWithUser(eat.getId());
            if (old != null) {
                eat.setUid(old.getUid());
            }
        }

        String error = validate(eat.getUid() == null ? null : String.valueOf(eat.getUid()),
                eat.getBreakfast(), eat.getLunch(), eat.getDinner());

        // 校验失败不能直接 forward JSP：当前请求是 PUT，JSP 只接受 GET/POST，
        // 所以用重定向回编辑页（GET），通过 flash 属性带提示消息。
        if (error != null) {
            redirectAttributes.addFlashAttribute("msg", error);
            return "redirect:" + editUrl(eat.getId(), pageNum, keyword);
        }

        boolean flag = eatRecordService.updateEatRecordSelective(eat);
        if (!flag) {
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(eat.getId(), pageNum, keyword);
        }
        // 转：回到原来的那一页，并保留筛选条件
        return "redirect:" + listUrl(pageNum, keyword);
    }

    /**
     * 删除饮食记录（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 默认发 POST，这里通过 _method=DELETE 由 HiddenHttpMethodFilter
     * 转成 DELETE，所以用 @DeleteMapping 接收。
     * id 是请求参数（@RequestParam），不是路径参数。
     */
    @DeleteMapping(value = "/delEatRecord.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delEatRecord(@RequestParam("id") Integer id) {
        JSONObject result = new JSONObject();
        // 调：调用删除的业务
        boolean success = eatRecordService.delEatRecord(id == null ? null : id.longValue());
        result.put("success", success);
        result.put("msg", success ? "删除成功" : "删除失败，该记录不存在");
        return result.toJSONString();
    }

    /**
     * 接收“添加饮食记录”模态框的 AJAX 录入请求。
     * 表单参数通过 @RequestParam Map 接收，返回 JSON 给页面判断成功/失败。
     */
    @PostMapping(value = "/addEatRecord.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addEatRecord(@RequestParam Map<String, String> params) {
        JSONObject result = new JSONObject();

        // 列表页模态框的输入框 name 是 user.uid，两种写法都兼容
        String uid = params.get("uid");
        if (isBlank(uid)) {
            uid = params.get("user.uid");
        }
        String breakfast = params.get("breakfast");
        String lunch = params.get("lunch");
        String dinner = params.get("dinner");

        // 业务判断：非空 + 用户存在 + 文字长度
        String error = validate(uid, breakfast, lunch, dinner);
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        EatRecord record = new EatRecord();
        record.setUid(Integer.valueOf(uid.trim()));
        record.setBreakfast(breakfast.trim());
        record.setLunch(lunch.trim());
        record.setDinner(dinner.trim());
        // 创建时间由系统自动填入（不采用页面或请求里的时间）
        record.setAddtime(new Date());

        // 用只插入非空字段的方法，避免把 addtime 显式写成 null
        boolean success = eatRecordService.addEatRecordSelective(record);
        result.put("success", success);
        result.put("msg", success ? "添加成功" : "添加失败，请稍后重试");
        return result.toJSONString();
    }

    // ==================== 饮食记录管理：AI分析（AI饮食健康分析） ====================

    /**
     * 打开饮食记录AI分析页面（列表中以弹层 iframe 打开）。
     * 页面展示本条饮食记录详情和该用户近期的其他饮食记录，
     * 并自动通过 AJAX 调用 POST /eat/aiAnalyze/{id}.do 获取AI饮食分析结果。
     */
    @GetMapping("/aiAnalyze/{id}.do")
    public String toAiAnalyze(@PathVariable Integer id, Model model) {
        EatRecord eat = (id == null || id <= 0) ? null : eatRecordService.getEatRecordWithUser(id);
        if (eat == null) {
            return "redirect:/eat/getEatRecordPage/1.do";
        }
        // 该用户的基本信息（用于展示和提示词，含性别、年龄）
        User user = eat.getUid() == null ? null : userService.getUserById(eat.getUid().longValue());
        // 该用户的其他饮食记录（排除当前记录），供页面展示最近 3 条和分析参考
        List<EatRecord> recentList = otherEatRecords(eat);
        model.addAttribute("eat", eat);
        model.addAttribute("user", user);
        model.addAttribute("recentList", recentList);
        model.addAttribute("recentCount", recentList.size());
        return "aEat_ai";
    }

    /**
     * 饮食记录AI分析接口（AJAX）：
     * 根据本条饮食记录（早、午、晚餐）并结合该用户近期的其他饮食记录，
     * 调用大模型分析饮食结构是否合理，返回 JSON。
     */
    @PostMapping(value = "/aiAnalyze/{id}.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String aiAnalyze(@PathVariable Integer id) {
        EatRecord eat = (id == null || id <= 0) ? null : eatRecordService.getEatRecordWithUser(id);
        if (eat == null) {
            JSONObject fail = new JSONObject();
            fail.put("success", false);
            fail.put("mode", "AI饮食分析");
            fail.put("content", "");
            fail.put("message", "饮食记录不存在，无法进行AI饮食分析。");
            return fail.toJSONString();
        }
        User user = eat.getUid() == null ? null : userService.getUserById(eat.getUid().longValue());
        return JSON.toJSONString(aiDiagnosisService.eatAnalysis(eat, user,
                eatRecordService.getEatRecordsByUid(eat.getUid())));
    }

    // 查询该用户的其他饮食记录（排除当前记录，按时间倒序）
    private List<EatRecord> otherEatRecords(EatRecord current) {
        List<EatRecord> result = new ArrayList<EatRecord>();
        if (current == null || current.getUid() == null) {
            return result;
        }
        List<EatRecord> all = eatRecordService.getEatRecordsByUid(current.getUid());
        if (all == null) {
            return result;
        }
        for (EatRecord r : all) {
            if (r == null) {
                continue;
            }
            if (current.getId() == null || !current.getId().equals(r.getId())) {
                result.add(r);
            }
        }
        return result;
    }

    /**
     * 校验录入数据：非空 + 用户编号合法且存在 + 三餐文字长度。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validate(String uid, String breakfast, String lunch, String dinner) {
        if (isBlank(uid) || isBlank(breakfast) || isBlank(lunch) || isBlank(dinner)) {
            return "所有数据不能为空，请填写完整！";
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
        // 用户编号必须真实存在，否则记录查不到用户
        User user = userService.getUserById((long) uidValue);
        if (user == null) {
            return "用户编号不存在，请重新选择用户";
        }

        String bok = breakfast.trim();
        if (bok.length() > MAX_TEXT_LENGTH) {
            return "早餐内容不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        String lok = lunch.trim();
        if (lok.length() > MAX_TEXT_LENGTH) {
            return "午餐内容不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        String dok = dinner.trim();
        if (dok.length() > MAX_TEXT_LENGTH) {
            return "晚餐内容不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        return null;
    }

    // 列表地址：无筛选条件时不拼接 keyword 路径
    private String listUrl(Integer pageNum, String keyword) {
        return "/eat/getEatRecordPage/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 编辑页地址：同样保留筛选条件
    private String editUrl(Integer id, Integer pageNum, String keyword) {
        return "/eat/getEatRecordById/" + id + "/" + pageNum + pathKeyword(keyword) + ".do";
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
