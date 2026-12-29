package com.syh.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.SportRecord;
import com.syh.pojo.User;
import com.syh.service.AIDiagnosisService;
import com.syh.service.SportRecordService;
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
 * 运动记录管理控制器（管理员端）。
 * 参照 JkXinXiController、EatRecordController 的实现方式：
 * 查询用 GET + 路径参数，修改用 PUT，删除用 DELETE，添加用 POST 返回 JSON。
 */
@Controller
@RequestMapping("/sport")
public class SportRecordController {

    // 每页显示 5 条
    private static final int PAGE_SIZE = 5;

    // 与数据库 sport_record 表 exercise_event/exercise_duration/exercise_content 的 varchar(200) 对应
    private static final int MAX_TEXT_LENGTH = 200;

    @Autowired
    private SportRecordService sportRecordService;

    @Autowired
    private UserService userService;

    // AI 诊断业务：运动记录的AI运动健康分析
    @Autowired
    private AIDiagnosisService aiDiagnosisService;

    /**
     * 分页查询运动记录（不带筛选条件）。
     */
    @GetMapping("/getSportRecordPage/{pageNum}.do")
    public String getSportRecordPage(@PathVariable Integer pageNum, Model model) {
        return loadList(pageNum, null, model);
    }

    /**
     * 分页查询运动记录（带筛选条件）。
     * keyword 只对用户姓名做模糊匹配。
     */
    @GetMapping("/getSportRecordPage/{pageNum}/{keyword}.do")
    public String getSportRecordPageByKeyword(@PathVariable Integer pageNum,
                                              @PathVariable String keyword,
                                              Model model) {
        return loadList(pageNum, keyword, model);
    }

    // 分页查询公共处理：查询数据、回显筛选条件、准备添加模态框的用户下拉
    private String loadList(Integer pageNum, String keyword, Model model) {
        // 调：调用分页业务，把筛选条件传给业务层
        PageInfo<SportRecord> page = sportRecordService.getSportRecordPage(pageNum, PAGE_SIZE, keyword);
        // 存：把客户端要展示的数据保存到模型当中
        model.addAttribute("page", page);
        // 回显筛选条件
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        // 添加模态框的用户下拉先由服务端渲染，避免第一次打开时 AJAX 还没返回
        model.addAttribute("userList", userService.getAllUser());
        // 转：跳转页面
        return "aSport_list";
    }

    /**
     * 根据id查询运动记录，跳转到编辑页面。
     * pageNum 是列表当前页码，编辑完成后用它回到原页。
     */
    @GetMapping("/getSportRecordById/{id}/{pageNum}.do")
    public String getSportRecordById(@PathVariable Integer id,
                                     @PathVariable Integer pageNum,
                                     Model model) {
        return loadEdit(id, pageNum, null, model);
    }

    // 带筛选条件跳编辑页，编辑完成后回到带条件的列表
    @GetMapping("/getSportRecordById/{id}/{pageNum}/{keyword}.do")
    public String getSportRecordByIdWithKeyword(@PathVariable Integer id,
                                                @PathVariable Integer pageNum,
                                                @PathVariable String keyword,
                                                Model model) {
        return loadEdit(id, pageNum, keyword, model);
    }

    private String loadEdit(Integer id, Integer pageNum, String keyword, Model model) {
        SportRecord sport = sportRecordService.getSportRecordWithUser(id);
        if (sport == null) {
            return "redirect:" + listUrl(pageNum, keyword);
        }
        model.addAttribute("sport", sport);
        model.addAttribute("pageNum", pageNum);
        // 编辑页的用户下拉选项（服务端渲染，当前用户默认选中）
        model.addAttribute("userList", userService.getAllUser());
        // 回显筛选条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "aSport_edit";
    }

    /**
     * 接收编辑请求。
     * 表单本身是 POST，通过 hidden 的 _method=put 由 HiddenHttpMethodFilter 转成 PUT，
     * 所以这里用 @PutMapping 接收。
     */
    @PutMapping("/updateSportRecord/{pageNum}.do")
    public String updateSportRecord(SportRecord sport,
                                    @PathVariable Integer pageNum,
                                    RedirectAttributes redirectAttributes) {
        return doUpdate(sport, pageNum, null, redirectAttributes);
    }

    // 带筛选条件的编辑提交
    @PutMapping("/updateSportRecord/{pageNum}/{keyword}.do")
    public String updateSportRecordWithKeyword(SportRecord sport,
                                               @PathVariable Integer pageNum,
                                               @PathVariable String keyword,
                                               RedirectAttributes redirectAttributes) {
        return doUpdate(sport, pageNum, keyword, redirectAttributes);
    }

    private String doUpdate(SportRecord sport, Integer pageNum, String keyword,
                            RedirectAttributes redirectAttributes) {
        // 业务判断：必须能确定要修改哪条记录
        if (sport == null || sport.getId() == null || sport.getId() <= 0) {
            redirectAttributes.addFlashAttribute("msg", "运动记录id不能为空");
            return "redirect:" + listUrl(pageNum, keyword);
        }

        // 编辑页的用户是下拉选择，表单字段名是 uid；
        // 若未选中用户导致 uid 为空，这里沿用数据库里原来的用户，避免把 uid 改成 null
        if (sport.getUid() == null) {
            SportRecord old = sportRecordService.getSportRecordWithUser(sport.getId());
            if (old != null) {
                sport.setUid(old.getUid());
            }
        }

        String error = validate(sport.getUid() == null ? null : String.valueOf(sport.getUid()),
                sport.getExerciseEvent(), sport.getExerciseDuration(), sport.getExerciseContent());

        // 校验失败不能直接 forward JSP：当前请求是 PUT，JSP 只接受 GET/POST，
        // 所以用重定向回编辑页（GET），通过 flash 属性带提示消息。
        if (error != null) {
            redirectAttributes.addFlashAttribute("msg", error);
            return "redirect:" + editUrl(sport.getId(), pageNum, keyword);
        }

        boolean flag = sportRecordService.updateSportRecordSelective(sport);
        if (!flag) {
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(sport.getId(), pageNum, keyword);
        }
        // 转：回到原来的那一页，并保留筛选条件
        return "redirect:" + listUrl(pageNum, keyword);
    }

    /**
     * 删除运动记录（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 默认发 POST，这里通过 _method=DELETE 由 HiddenHttpMethodFilter
     * 转成 DELETE，所以用 @DeleteMapping 接收。
     * id 是请求参数（@RequestParam），不是路径参数。
     */
    @DeleteMapping(value = "/delSportRecord.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delSportRecord(@RequestParam("id") Integer id) {
        JSONObject result = new JSONObject();
        // 调：调用删除的业务
        boolean success = sportRecordService.delSportRecord(id == null ? null : id.longValue());
        result.put("success", success);
        result.put("msg", success ? "删除成功" : "删除失败，该记录不存在");
        return result.toJSONString();
    }

    /**
     * 接收“添加运动记录”模态框的 AJAX 录入请求。
     * 表单参数通过 @RequestParam Map 接收，返回 JSON 给页面判断成功/失败。
     */
    @PostMapping(value = "/addSportRecord.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addSportRecord(@RequestParam Map<String, String> params) {
        JSONObject result = new JSONObject();

        // 列表页模态框的用户下拉 name 是 uid，同时兼容 user.uid 写法
        String uid = params.get("uid");
        if (isBlank(uid)) {
            uid = params.get("user.uid");
        }
        // 模态框输入框沿用原来的下划线命名，同时兼容驼峰写法
        String exerciseEvent = params.get("exercise_event");
        if (exerciseEvent == null) {
            exerciseEvent = params.get("exerciseEvent");
        }
        String exerciseDuration = params.get("exercise_duration");
        if (exerciseDuration == null) {
            exerciseDuration = params.get("exerciseDuration");
        }
        String exerciseContent = params.get("exercise_content");
        if (exerciseContent == null) {
            exerciseContent = params.get("exerciseContent");
        }

        // 业务判断：非空 + 用户存在 + 文字长度
        String error = validate(uid, exerciseEvent, exerciseDuration, exerciseContent);
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        SportRecord record = new SportRecord();
        record.setUid(Integer.valueOf(uid.trim()));
        record.setExerciseEvent(exerciseEvent.trim());
        record.setExerciseDuration(exerciseDuration.trim());
        record.setExerciseContent(exerciseContent.trim());
        // 创建时间由系统自动填入（不采用页面或请求里的时间）
        record.setAddtime(new Date());

        // 用只插入非空字段的方法，避免把 addtime 显式写成 null
        boolean success = sportRecordService.addSportRecordSelective(record);
        result.put("success", success);
        result.put("msg", success ? "添加成功" : "添加失败，请稍后重试");
        return result.toJSONString();
    }

    // ==================== 运动记录管理：AI分析（AI运动健康分析） ====================

    /**
     * 打开运动记录AI分析页面（列表中以弹层 iframe 打开）。
     * 页面展示本条运动记录详情和该用户近期的其他运动记录，
     * 并自动通过 AJAX 调用 POST /sport/aiAnalyze/{id}.do 获取AI运动分析结果。
     */
    @GetMapping("/aiAnalyze/{id}.do")
    public String toAiAnalyze(@PathVariable Integer id, Model model) {
        SportRecord sport = (id == null || id <= 0) ? null : sportRecordService.getSportRecordWithUser(id);
        if (sport == null) {
            return "redirect:/sport/getSportRecordPage/1.do";
        }
        // 该用户的基本信息（用于展示和提示词，含性别、年龄）
        User user = sport.getUid() == null ? null : userService.getUserById(sport.getUid().longValue());
        // 该用户的其他运动记录（排除当前记录），供页面展示最近 3 条和分析参考
        List<SportRecord> recentList = otherSportRecords(sport);
        model.addAttribute("sport", sport);
        model.addAttribute("user", user);
        model.addAttribute("recentList", recentList);
        model.addAttribute("recentCount", recentList.size());
        return "aSport_ai";
    }

    /**
     * 运动记录AI分析接口（AJAX）：
     * 根据本条运动记录（锻炼项目、锻炼时长、锻炼内容）并结合该用户近期的其他运动记录，
     * 调用大模型分析运动安排是否合理，返回 JSON。
     */
    @PostMapping(value = "/aiAnalyze/{id}.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String aiAnalyze(@PathVariable Integer id) {
        SportRecord sport = (id == null || id <= 0) ? null : sportRecordService.getSportRecordWithUser(id);
        if (sport == null) {
            JSONObject fail = new JSONObject();
            fail.put("success", false);
            fail.put("mode", "AI运动分析");
            fail.put("content", "");
            fail.put("message", "运动记录不存在，无法进行AI运动分析。");
            return fail.toJSONString();
        }
        User user = sport.getUid() == null ? null : userService.getUserById(sport.getUid().longValue());
        return JSON.toJSONString(aiDiagnosisService.sportAnalysis(sport, user,
                sportRecordService.getSportRecordsByUid(sport.getUid())));
    }

    // 查询该用户的其他运动记录（排除当前记录，按时间倒序）
    private List<SportRecord> otherSportRecords(SportRecord current) {
        List<SportRecord> result = new ArrayList<SportRecord>();
        if (current == null || current.getUid() == null) {
            return result;
        }
        List<SportRecord> all = sportRecordService.getSportRecordsByUid(current.getUid());
        if (all == null) {
            return result;
        }
        for (SportRecord r : all) {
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
     * 校验录入数据：非空 + 用户编号合法且存在 + 锻炼项目/时长/内容长度。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validate(String uid, String exerciseEvent, String exerciseDuration,
                            String exerciseContent) {
        if (isBlank(uid) || isBlank(exerciseEvent) || isBlank(exerciseDuration)
                || isBlank(exerciseContent)) {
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

        String event = exerciseEvent.trim();
        if (event.length() > MAX_TEXT_LENGTH) {
            return "锻炼项目不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        String duration = exerciseDuration.trim();
        if (duration.length() > MAX_TEXT_LENGTH) {
            return "锻炼时长不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        String content = exerciseContent.trim();
        if (content.length() > MAX_TEXT_LENGTH) {
            return "锻炼内容不能超过 " + MAX_TEXT_LENGTH + " 个字";
        }
        return null;
    }

    // 列表地址：无筛选条件时不拼接 keyword 路径
    private String listUrl(Integer pageNum, String keyword) {
        return "/sport/getSportRecordPage/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 编辑页地址：同样保留筛选条件
    private String editUrl(Integer id, Integer pageNum, String keyword) {
        return "/sport/getSportRecordById/" + id + "/" + pageNum + pathKeyword(keyword) + ".do";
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
