package com.syh.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.JkXinxi;
import com.syh.service.JkXinxiService;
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
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/jkxx")
public class JkXinXiController {

    // 每页显示 5 条
    private static final int PAGE_SIZE = 5;

    @Autowired
    private JkXinxiService jkXinXiService;

    @Autowired
    private UserService userService;

    //声明一个处理分页查询的请求方法:
    //method:提交方式.post(添加)  get(查询)  delete(删除) put(修改)
    //不带查询条件的分页
    @RequestMapping(value = "/getJKXinXiPage/{pageNum}.do",
            method = RequestMethod.GET)
    public String getJKXinXiPage(@PathVariable Integer pageNum,
                                 Model model) {
        return loadList(pageNum, null, model);
    }

    //带查询条件的分页：{name} 是用户姓名，路径上携带查询条件
    @GetMapping("/getJKXinXiPage/{pageNum}/{name}.do")
    public String getJKXinXiPageByName(@PathVariable Integer pageNum,
                                       @PathVariable String name,
                                       Model model) {
        return loadList(pageNum, name, model);
    }

    // 分页查询公共处理：查询数据、回显查询条件、准备添加模态框的用户下拉
    private String loadList(Integer pageNum, String name, Model model) {
        //调:调用对应的业务,把查询条件传给分页业务
        PageInfo<JkXinxi> page = jkXinXiService.getJKXinXiPage(pageNum, PAGE_SIZE, name);
        //存:把客户端要展示的数据保存到模型当中.
        model.addAttribute("page", page);
        //回显查询条件
        model.addAttribute("name", name == null ? "" : name);
        // 添加模态框的用户下拉也先由服务端渲染，避免第一次打开时 AJAX 还没返回
        model.addAttribute("userList", userService.getAllUser());
        //转:跳转页面.
        return "aJKXinxi_list";
    }

    /**
     * 根据id查询健康信息，跳转到编辑页面。
     * pageNum 是列表当前页码，编辑完成后用它回到原页。
     */
    @GetMapping("/getJKXinXiById/{id}/{pageNum}.do")
    public String getJKXinXiById(@PathVariable Integer id,
                                 @PathVariable Integer pageNum,
                                 Model model) {
        return loadEdit(id, pageNum, null, model);
    }

    // 带查询条件跳编辑页，编辑完成后回到带条件的列表
    @GetMapping("/getJKXinXiById/{id}/{pageNum}/{name}.do")
    public String getJKXinXiByIdWithName(@PathVariable Integer id,
                                         @PathVariable Integer pageNum,
                                         @PathVariable String name,
                                         Model model) {
        return loadEdit(id, pageNum, name, model);
    }

    private String loadEdit(Integer id, Integer pageNum, String name, Model model) {
        JkXinxi jk = jkXinXiService.getJkXinxiById(id);
        if (jk == null) {
            return "redirect:" + listUrl(pageNum, name);
        }
        model.addAttribute("jk", jk);
        model.addAttribute("pageNum", pageNum);
        // 回显查询条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("name", name == null ? "" : name);
        // 先把全部用户放到下拉列表，避免 AJAX 还没返回时只能看到原用户
        model.addAttribute("userList", userService.getAllUser());
        return "aJKXinxi_edit";
    }

    /**
     * 接收编辑请求。
     * 表单本身是 POST，通过 hidden 的 _method=put 由 HiddenHttpMethodFilter 转成 PUT，
     * 所以这里用 @PutMapping 接收。
     */
    @PutMapping("/updateJKXinXi/{pageNum}.do")
    public String updateJKXinXi(JkXinxi jk,
                                @PathVariable Integer pageNum,
                                RedirectAttributes redirectAttributes) {
        return doUpdate(jk, pageNum, null, redirectAttributes);
    }

    // 带查询条件的编辑提交
    @PutMapping("/updateJKXinXi/{pageNum}/{name}.do")
    public String updateJKXinXiWithName(JkXinxi jk,
                                        @PathVariable Integer pageNum,
                                        @PathVariable String name,
                                        RedirectAttributes redirectAttributes) {
        return doUpdate(jk, pageNum, name, redirectAttributes);
    }

    private String doUpdate(JkXinxi jk, Integer pageNum, String name,
                            RedirectAttributes redirectAttributes) {
        String uid = (jk == null || jk.getUser() == null || jk.getUser().getUid() == null)
                ? null : String.valueOf(jk.getUser().getUid());
        String error = (jk == null) ? "数据不能为空"
                : validate(uid, jk.getHeight(), jk.getWeight(),
                jk.getBloodPressure(), jk.getHeartRate());

        // 业务判断：id、用户和各项数据都不能为空，且数值在范围内。
        // 校验失败不能直接 forward JSP：当前请求是 PUT，JSP 只接受 GET/POST，
        // 所以用重定向回编辑页（GET），通过 flash 属性带提示消息。
        if (jk == null || jk.getId() == null || error != null) {
            redirectAttributes.addFlashAttribute("msg", error != null ? error : "健康信息id不能为空");
            if (jk != null && jk.getId() != null) {
                return "redirect:" + editUrl(jk.getId(), pageNum, name);
            }
            return "redirect:" + listUrl(pageNum, name);
        }

        boolean flag = jkXinXiService.updateJkXinxi(jk);
        if (!flag) {
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(jk.getId(), pageNum, name);
        }
        // 转：回到原来的那一页，并保留查询条件
        return "redirect:" + listUrl(pageNum, name);
    }

    /**
     * 删除健康信息（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 默认发 POST，这里通过 hidden 的 _method=DELETE 由
     * HiddenHttpMethodFilter 转成 DELETE，所以用 @DeleteMapping 接收。
     * id 是请求参数（@RequestParam），不是路径参数。
     */
    @DeleteMapping(value = "/delJKXinXi.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delJKXinXi(@RequestParam("id") Integer id) {
        JSONObject result = new JSONObject();
        // 调：调用删除的业务
        boolean success = jkXinXiService.delJkXinxi(id);
        result.put("success", success);
        result.put("msg", success ? "删除成功" : "删除失败，该记录不存在");
        return result.toJSONString();
    }

    /**
     * 按查询条件导出健康信息（Ajax）。
     * 查询条件仍是页面搜索框里的用户姓名（name），查出符合条件的全部记录（不分页），
     * 返回 JSON 数组，页面用 layui 的 excel 模块生成 xlsx 并下载到本地磁盘。
     */
    @GetMapping(value = "/exportJKXinXi.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String exportJKXinXi(@RequestParam(value = "name", required = false) String name) {
        List<JkXinxi> list = jkXinXiService.getJkXinxiByName(name);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        JSONArray array = new JSONArray();
        for (JkXinxi jk : list) {
            JSONObject item = new JSONObject();
            item.put("id", jk.getId());
            item.put("addtime", jk.getAddtime() == null ? "" : sdf.format(jk.getAddtime()));
            Integer uid = (jk.getUser() != null && jk.getUser().getUid() != null)
                    ? jk.getUser().getUid() : jk.getUid();
            item.put("uid", uid);
            item.put("name", (jk.getUser() != null && jk.getUser().getName() != null)
                    ? jk.getUser().getName() : "");
            item.put("height", jk.getHeight());
            item.put("weight", jk.getWeight());
            item.put("bloodPressure", jk.getBloodPressure());
            item.put("heartRate", jk.getHeartRate());
            item.put("updateTime", jk.getUpdateTime() == null ? "" : sdf.format(jk.getUpdateTime()));
            array.add(item);
        }
        return array.toJSONString();
    }

    // 列表地址：无查询条件时不拼接 name 路径
    private String listUrl(Integer pageNum, String name) {
        return "/jkxx/getJKXinXiPage/" + pageNum + pathName(name) + ".do";
    }

    // 编辑页地址：同样保留查询条件
    private String editUrl(Integer id, Integer pageNum, String name) {
        return "/jkxx/getJKXinXiById/" + id + "/" + pageNum + pathName(name) + ".do";
    }

    // 把姓名编码成路径片段（中文需要 URL 编码，空格用 %20 而不是 +）
    private String pathName(String name) {
        if (isBlank(name)) {
            return "";
        }
        try {
            return "/" + URLEncoder.encode(name.trim(), "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    /**
     * 接收“添加健康信息”模态框的 AJAX 录入请求。
     * 表单参数通过 @RequestParam Map 接收，返回 JSON 给页面判断成功/失败。
     */
    @PostMapping(value = "/addJKXinXi.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addJKXinXi(@RequestParam Map<String, String> params) {
        JSONObject result = new JSONObject();

        String uid = params.get("uid");
        String height = params.get("height");
        String weight = params.get("weight");
        String bloodPressure = params.get("blood_pressure");
        String heartRate = params.get("heart_rate");

        // 业务判断：非空 + 数值范围校验
        String error = validate(uid, height, weight, bloodPressure, heartRate);
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        // 把表单的键值对封装成 Map，交给业务层录入
        Map<String, Object> map = new HashMap<>();
        map.put("uid", uid.trim());
        map.put("height", height.trim());
        map.put("weight", weight.trim());
        map.put("blood_pressure", bloodPressure.trim());
        map.put("heart_rate", heartRate.trim());

        boolean success = jkXinXiService.addJkXinxi(map);
        result.put("success", success);
        result.put("msg", success ? "添加成功" : "添加失败，请稍后重试");
        return result.toJSONString();
    }

    /**
     * 校验录入数据：非空 + 数值范围。
     * 返回 null 表示校验通过，否则返回要提示给用户的文字。
     */
    private String validate(String uid, String height, String weight,
                            String bloodPressure, String heartRate) {
        if (isBlank(uid) || isBlank(height) || isBlank(weight)
                || isBlank(bloodPressure) || isBlank(heartRate)) {
            return "所有数据不能为空，请填写完整！";
        }

        double heightValue;
        try {
            heightValue = Double.parseDouble(height.trim());
        } catch (NumberFormatException e) {
            return "身高必须是数字";
        }
        if (heightValue < 1 || heightValue > 300) {
            return "身高必须在 1-300 cm 之间";
        }

        double weightValue;
        try {
            weightValue = Double.parseDouble(weight.trim());
        } catch (NumberFormatException e) {
            return "体重必须是数字";
        }
        if (weightValue < 1 || weightValue > 200) {
            return "体重必须在 1-200 kg 之间";
        }

        String bp = bloodPressure.trim();
        if (!bp.matches("\\d{1,3}\\s*/\\s*\\d{1,3}")) {
            return "血压格式应为高压/低压，例如 120/80";
        }
        String[] bpParts = bp.split("/");
        int systolic;
        int diastolic;
        try {
            systolic = Integer.parseInt(bpParts[0].trim());
            diastolic = Integer.parseInt(bpParts[1].trim());
        } catch (NumberFormatException e) {
            return "血压格式应为高压/低压，例如 120/80";
        }
        if (systolic < 1 || systolic > 300) {
            return "收缩压（高压）必须在 1-300 之间";
        }
        if (diastolic < 1 || diastolic > 200) {
            return "舒张压（低压）必须在 1-200 之间";
        }
        if (systolic <= diastolic) {
            return "收缩压（高压）必须大于舒张压（低压）";
        }

        String hr = heartRate.trim();
        int heartRateValue;
        try {
            heartRateValue = Integer.parseInt(hr);
        } catch (NumberFormatException e) {
            return "心率必须是整数";
        }
        if (heartRateValue < 30 || heartRateValue > 250) {
            return "心率必须在 30-250 次/分钟之间";
        }
        return null;
    }

    // 判断字符串是否为空（null 或只有空白字符）
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
