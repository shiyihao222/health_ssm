package com.syh.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.github.pagehelper.PageInfo;
import com.syh.pojo.Doctor;
import com.syh.pojo.JkPinggu;
import com.syh.pojo.Message;
import com.syh.service.AIDiagnosisService;
import com.syh.service.DoctorService;
import com.syh.service.JkPingguService;
import com.syh.service.MessageService;
import com.syh.util.IdCardUtil;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/**
 * 医生控制器
 * 1. 医生注册：注册页跳转、账号重复验证、接收注册请求（含照片上传）。
 * 2. 医生管理（管理员端）：分页/条件查询、添加、编辑、删除。
 * 实现方式与 UserController 保持一致。
 */
@Controller
@RequestMapping("/doctor")
public class DoctorController {

    // 医生管理列表每页显示 5 条
    private static final int PAGE_SIZE = 5;

    // 允许上传的照片后缀
    private static final List<String> PHOTO_EXT =
            Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp");

    // 照片保存目录（相对 webapp 根），对外访问路径是 /upload/文件名
    private static final String UPLOAD_DIR = "/upload";

    // 本地项目文件夹里的副本目录（相对项目根），保证工程里能看到上传的图片
    private static final String LOCAL_UPLOAD_SUB = "src/main/webapp/upload";

    // upload.properties 里手工指定的本地目录，为空则按部署路径自动推断
    private static final String CONFIGURED_LOCAL_DIR;

    static {
        String value = null;
        try (InputStream in = DoctorController.class.getClassLoader()
                .getResourceAsStream("upload.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                String v = props.getProperty("local.upload.dir");
                if (v != null && !v.trim().isEmpty()) {
                    value = v.trim();
                }
            }
        } catch (IOException e) {
            System.out.println("[upload] 读取 upload.properties 失败，改用自动推断：" + e.getMessage());
        }
        CONFIGURED_LOCAL_DIR = value;
    }

    // 声明业务对象，由 Spring 自动装配
    @Autowired
    private DoctorService doctorService;

    // AI 诊断业务：面相分析调用多模态大模型，工作分析调用文本大模型
    @Autowired
    private AIDiagnosisService aiDiagnosisService;

    // 健康评估业务：医生AI分析时读取该医生做出的健康评估记录
    @Autowired
    private JkPingguService jkPingguService;

    // 问答记录业务：医生AI分析时读取该医生回复过的问答记录
    @Autowired
    private MessageService messageService;

    // ==================== 医生注册 ====================

    /**
     * 打开医生注册页面。
     * JSP 放在 WEB-INF 下，浏览器不能直接访问，必须由控制器转发。
     */
    @GetMapping("/toZhuCe.do")
    public String toZhuCe() {
        return "d_zhuCe";
    }

    /**
     * 根据账号查询（Ajax），用于注册时的账号重复验证。
     * 页面在账号输入框失焦时调用，实时提示“可以使用 / 已被注册”，
     * 提交注册前也会再调一次，避免用户绕过检测。
     */
    @GetMapping(value = "/getDoctorByAcc.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String getDoctorByAcc(@RequestParam(value = "account", required = false) String account) {
        JSONObject result = new JSONObject();
        if (account == null || account.trim().isEmpty()) {
            result.put("exists", true);
            result.put("msg", "注册账号不能为空");
            return result.toJSONString();
        }
        if (account.trim().length() < 6) {
            result.put("exists", true);
            result.put("msg", "注册账号不得低于 6 位");
            return result.toJSONString();
        }
        // 调：根据账号查询业务，查得到说明已被注册
        boolean exists = doctorService.getDoctorByAcc(account.trim()) != null;
        result.put("exists", exists);
        result.put("msg", exists ? "该账号已注册，请更换账号" : "账号可以使用");
        return result.toJSONString();
    }

    /**
     * 接收注册请求（Ajax + multipart/form-data），返回 JSON。
     * 表单里的普通字段（d_account、d_pwd、d_name……）自动封装成 Doctor 对象；
     * 照片文件用 MultipartFile 接收，由 springmvc.xml 里的
     * CommonsMultipartResolver 负责解析。
     */
    @PostMapping(value = "/register.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String register(Doctor doctor,
                           @RequestParam(value = "photofile", required = false) MultipartFile photofile,
                           HttpServletRequest request) {
        JSONObject result = new JSONObject();

        // 1.先查账号是否重复，重复就不必浪费一次文件上传
        if (doctor.getD_account() != null
                && doctorService.getDoctorByAcc(doctor.getD_account()) != null) {
            result.put("success", false);
            result.put("msg", "该账号已注册，请更换账号");
            return result.toJSONString();
        }

        // 2.处理照片上传
        if (photofile == null || photofile.isEmpty()) {
            result.put("success", false);
            result.put("msg", "请选择照片图片");
            return result.toJSONString();
        }
        String originalName = photofile.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.lastIndexOf('.') > -1) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }
        if (!PHOTO_EXT.contains(ext)) {
            result.put("success", false);
            result.put("msg", "照片只支持 jpg、jpeg、png、gif、bmp、webp 格式");
            return result.toJSONString();
        }

        // 上传到 webapp/upload 目录；文件名用 UUID，避免同名覆盖
        // getRealPath 拿到的是服务器上该项目的真实磁盘路径（war 未解压时可能为 null）
        String uploadPath = request.getServletContext().getRealPath(UPLOAD_DIR);
        if (uploadPath == null) {
            result.put("success", false);
            result.put("msg", "上传目录不可用，请检查服务器部署方式");
            return result.toJSONString();
        }
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            result.put("success", false);
            result.put("msg", "上传目录创建失败，请联系管理员");
            return result.toJSONString();
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File target = new File(dir, fileName);
        File localCopy;
        try {
            // transferTo：把临时文件写到目标路径，是文件上传的核心方法
            photofile.transferTo(target);
            // 数据库只存访问路径，不存文件内容
            doctor.setPhoto(UPLOAD_DIR + "/" + fileName);
            // 再往本地项目文件夹（src/main/webapp/upload）存一份副本
            localCopy = copyToLocalProject(target, fileName, uploadPath);
        } catch (Exception e) {
            result.put("success", false);
            result.put("msg", "照片上传失败，请重试");
            return result.toJSONString();
        }

        // 3.调用注册业务，业务层统一做长度/格式/账号重复等校验
        String error = doctorService.register(doctor);
        if (error != null) {
            // 注册失败要把刚上传的图片删掉，避免留下垃圾文件（服务器目录和项目副本都要删）
            target.delete();
            if (localCopy != null) {
                localCopy.delete();
            }
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        result.put("success", true);
        result.put("msg", "注册成功");
        return result.toJSONString();
    }

    /**
     * 全查医生，返回 JSON 数组给健康评估等页面的医生下拉列表使用。
     * 只返回下拉列表需要的字段（编号、姓名），避免把密码等敏感信息传到前端。
     */
    @GetMapping(value = "/getAllDoctor.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String getAllDoctor() {
        List<Doctor> doctors = doctorService.getAllDoctor();
        JSONArray array = new JSONArray();
        for (Doctor doctor : doctors) {
            JSONObject item = new JSONObject();
            item.put("d_id", doctor.getD_id());
            item.put("d_name", doctor.getD_name());
            array.add(item);
        }
        return array.toJSONString();
    }

    // ==================== 医生管理（管理员端） ====================

    /**
     * 分页查询医生（不带条件）。
     */
    @GetMapping("/getDoctorPage/{pageNum}.do")
    public String getDoctorPage(@PathVariable Integer pageNum, Model model) {
        return loadList(pageNum, null, model);
    }

    /**
     * 分页查询医生（带条件）。
     * keyword 可以是医生编号（精确）、账号或姓名（模糊）。
     */
    @GetMapping("/getDoctorPage/{pageNum}/{keyword}.do")
    public String getDoctorPageByKeyword(@PathVariable Integer pageNum,
                                         @PathVariable String keyword,
                                         Model model) {
        return loadList(pageNum, keyword, model);
    }

    // 分页查询公共处理：查询数据、回显查询条件
    private String loadList(Integer pageNum, String keyword, Model model) {
        PageInfo<Doctor> page = doctorService.getDoctorPage(pageNum, PAGE_SIZE, keyword);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "aDoctor_list";
    }

    /**
     * 根据医生编号查询医生，跳转到编辑页面。
     * pageNum 是列表当前页码，编辑完成后用它回到原页。
     */
    @GetMapping("/getDoctorById/{d_id}/{pageNum}.do")
    public String getDoctorById(@PathVariable Integer d_id,
                                @PathVariable Integer pageNum,
                                Model model) {
        return loadEdit(d_id, pageNum, null, model);
    }

    // 带查询条件跳编辑页，编辑完成后回到带条件的列表
    @GetMapping("/getDoctorById/{d_id}/{pageNum}/{keyword}.do")
    public String getDoctorByIdWithKeyword(@PathVariable Integer d_id,
                                           @PathVariable Integer pageNum,
                                           @PathVariable String keyword,
                                           Model model) {
        return loadEdit(d_id, pageNum, keyword, model);
    }

    private String loadEdit(Integer d_id, Integer pageNum, String keyword, Model model) {
        Doctor doctor = (d_id == null || d_id <= 0) ? null : doctorService.getDoctorById(d_id);
        if (doctor == null) {
            return "redirect:" + listUrl(pageNum, keyword);
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("pageNum", pageNum);
        // 回显查询条件，编辑页的“返回”和提交后的跳转都要带上
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "aDoctor_edit";
    }

    /**
     * 接收“添加医生”模态框的 AJAX 请求（multipart/form-data），返回 JSON。
     */
    @PostMapping(value = "/addDoctor.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String addDoctor(Doctor doctor,
                            @RequestParam(value = "photofile", required = false) MultipartFile photofile,
                            HttpServletRequest request) {
        JSONObject result = new JSONObject();

        normalizeDoctor(doctor);

        // 1.先做业务校验，校验失败不必上传文件
        String error = validateDoctorInfo(doctor, null);
        if (error != null) {
            result.put("success", false);
            result.put("msg", error);
            return result.toJSONString();
        }

        // 2.添加医生必须上传照片
        if (photofile == null || photofile.isEmpty()) {
            result.put("success", false);
            result.put("msg", "请选择个人照片");
            return result.toJSONString();
        }
        PhotoUpload upload = savePhoto(photofile, request);
        if (upload.error != null) {
            result.put("success", false);
            result.put("msg", upload.error);
            return result.toJSONString();
        }
        doctor.setPhoto(upload.path);

        // 3.写入数据库（只插入非空字段，addtime 由数据库自动生成）
        boolean success = doctorService.addDoctorSelective(doctor);
        if (!success) {
            deletePhoto(upload);
            result.put("success", false);
            result.put("msg", "添加失败，请稍后重试");
            return result.toJSONString();
        }

        result.put("success", true);
        result.put("msg", "添加成功");
        return result.toJSONString();
    }

    /**
     * 接收编辑请求（普通表单 POST + multipart/form-data）。
     * 表单里有文件上传，multipart 请求在过滤器阶段取不到 _method，
     * 所以这里直接用 POST 接收，成功后重定向回列表页。
     */
    @PostMapping("/updateDoctor/{pageNum}.do")
    public String updateDoctor(Doctor doctor,
                               @RequestParam(value = "photofile", required = false) MultipartFile photofile,
                               @PathVariable Integer pageNum,
                               RedirectAttributes redirectAttributes,
                               HttpServletRequest request) {
        return doUpdate(doctor, photofile, pageNum, null, redirectAttributes, request);
    }

    // 带查询条件的编辑提交
    @PostMapping("/updateDoctor/{pageNum}/{keyword}.do")
    public String updateDoctorWithKeyword(Doctor doctor,
                                          @RequestParam(value = "photofile", required = false) MultipartFile photofile,
                                          @PathVariable Integer pageNum,
                                          @PathVariable String keyword,
                                          RedirectAttributes redirectAttributes,
                                          HttpServletRequest request) {
        return doUpdate(doctor, photofile, pageNum, keyword, redirectAttributes, request);
    }

    private String doUpdate(Doctor doctor, MultipartFile photofile, Integer pageNum, String keyword,
                            RedirectAttributes redirectAttributes, HttpServletRequest request) {
        // 业务判断：必须能确定要修改哪个医生
        if (doctor == null || doctor.getD_id() == null || doctor.getD_id() <= 0) {
            redirectAttributes.addFlashAttribute("msg", "医生编号不能为空");
            return "redirect:" + listUrl(pageNum, keyword);
        }

        normalizeDoctor(doctor);
        String error = validateDoctorInfo(doctor, doctor.getD_id());
        if (error != null) {
            redirectAttributes.addFlashAttribute("msg", error);
            return "redirect:" + editUrl(doctor.getD_id(), pageNum, keyword);
        }

        // 没有重新选择图片时保留原照片（photo 传 null，动态 SQL 不会更新该列）
        doctor.setPhoto(null);
        PhotoUpload upload = null;
        if (photofile != null && !photofile.isEmpty()) {
            upload = savePhoto(photofile, request);
            if (upload.error != null) {
                redirectAttributes.addFlashAttribute("msg", upload.error);
                return "redirect:" + editUrl(doctor.getD_id(), pageNum, keyword);
            }
            doctor.setPhoto(upload.path);
        }

        boolean flag = doctorService.updateDoctorSelective(doctor);
        if (!flag) {
            deletePhoto(upload);
            redirectAttributes.addFlashAttribute("msg", "修改失败，请检查数据后重试");
            return "redirect:" + editUrl(doctor.getD_id(), pageNum, keyword);
        }
        // 转：回到原来的那一页，并保留查询条件
        return "redirect:" + listUrl(pageNum, keyword);
    }

    /**
     * 删除医生（AJAX 异步请求），返回 JSON 给页面判断。
     * 浏览器 AJAX 发 POST + _method=DELETE，由 HiddenHttpMethodFilter 转成 DELETE。
     */
    @DeleteMapping(value = "/delDoctor.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String delDoctor(@RequestParam("d_id") Integer d_id) {
        JSONObject result = new JSONObject();
        boolean success;
        String msg;
        try {
            success = d_id != null && doctorService.delDoctor(d_id);
            msg = success ? "删除成功" : "删除失败，该医生不存在";
        } catch (DataIntegrityViolationException e) {
            // jk_pinggu 表有外键引用 doctor，存在关联健康评估时数据库会拒绝删除
            success = false;
            msg = "删除失败，该医生存在关联的健康评估记录";
        }
        result.put("success", success);
        result.put("msg", msg);
        return result.toJSONString();
    }

    // ==================== 医生管理：AI分析（身份证解析 + 面相分析 + 工作分析） ====================

    /**
     * 打开医生AI分析页面（医生列表中以弹层 iframe 打开）。
     * 页面展示身份证号解析出的出生地、出生日期、性别、年龄，
     * 并自动通过 AJAX 调用 POST /doctor/aiAnalyze/{d_id}.do 获取面相分析、
     * POST /doctor/workAnalyze/{d_id}.do 获取基于健康评估和问答回复的医生工作分析。
     */
    @GetMapping("/aiAnalyze/{d_id}.do")
    public String toAiAnalyze(@PathVariable Integer d_id, Model model, HttpServletRequest request) {
        Doctor doctor = (d_id == null || d_id <= 0) ? null : doctorService.getDoctorById(d_id);
        if (doctor == null) {
            return "redirect:" + listUrl(1, null);
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("photoUrl", photoUrl(doctor));
        model.addAttribute("hasPhoto", resolveAvatarFile(doctor, request) != null);
        model.addAttribute("idInfo", IdCardUtil.analyze(doctor.getId_card()));

        // 医生工作分析的数据来源：该医生做出的健康评估、回复过的问答记录（均按时间倒序）
        List<JkPinggu> pingguList = jkPingguService.getJkPingguByDoctorId(d_id);
        List<Message> messageList = messageService.getMessageByDoctorId(d_id);
        model.addAttribute("pingguList", pingguList);
        model.addAttribute("messageList", messageList);
        model.addAttribute("pingguCount", pingguList.size());
        model.addAttribute("messageCount", messageList.size());
        return "aDoctor_ai";
    }

    /**
     * 医生AI分析接口（AJAX）：读取头像转成 data URL，调用多模态大模型生成面相分析，返回 JSON。
     */
    @PostMapping(value = "/aiAnalyze/{d_id}.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String aiAnalyze(@PathVariable Integer d_id, HttpServletRequest request) {
        JSONObject fail = new JSONObject();
        fail.put("mode", "AI面相分析");
        fail.put("content", "");
        Doctor doctor = (d_id == null || d_id <= 0) ? null : doctorService.getDoctorById(d_id);
        if (doctor == null) {
            fail.put("success", false);
            fail.put("message", "医生不存在，无法进行AI面相分析。");
            return fail.toJSONString();
        }
        File avatar = resolveAvatarFile(doctor, request);
        String photoDataUrl = null;
        if (avatar != null) {
            try {
                photoDataUrl = toDataUrl(avatar);
            } catch (Exception e) {
                fail.put("success", false);
                fail.put("message", "头像图片读取失败，无法进行面相分析。");
                return fail.toJSONString();
            }
        }
        return JSON.toJSONString(aiDiagnosisService.faceAnalysis(doctor, photoDataUrl));
    }

    /**
     * 医生AI工作分析接口（AJAX）：
     * 读取该医生做出的健康评估和回复过的问答记录，调用大模型分析其工作情况，返回 JSON。
     */
    @PostMapping(value = "/workAnalyze/{d_id}.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String workAnalyze(@PathVariable Integer d_id) {
        JSONObject fail = new JSONObject();
        fail.put("mode", "AI医生工作分析");
        fail.put("content", "");
        Doctor doctor = (d_id == null || d_id <= 0) ? null : doctorService.getDoctorById(d_id);
        if (doctor == null) {
            fail.put("success", false);
            fail.put("message", "医生不存在，无法进行AI医生工作分析。");
            return fail.toJSONString();
        }
        return JSON.toJSONString(aiDiagnosisService.doctorWorkAnalysis(doctor,
                jkPingguService.getJkPingguByDoctorId(d_id),
                messageService.getMessageByDoctorId(d_id)));
    }

    // 头像访问路径：http(s) 或 / 开头直接使用，否则拼 /upload/
    private String photoUrl(Doctor doctor) {
        String photo = doctor == null || doctor.getPhoto() == null ? "" : doctor.getPhoto().trim();
        if (photo.isEmpty()) {
            return "";
        }
        if (photo.startsWith("http://") || photo.startsWith("https://") || photo.startsWith("/")) {
            return photo;
        }
        return UPLOAD_DIR + "/" + photo;
    }

    // 定位医生头像文件：只取路径中的文件名，防止 ../ 越权读取
    private File resolveAvatarFile(Doctor doctor, HttpServletRequest request) {
        String photo = doctor == null || doctor.getPhoto() == null ? "" : doctor.getPhoto().trim();
        if (photo.isEmpty() || photo.startsWith("http://") || photo.startsWith("https://")) {
            return null;
        }
        String name = photo.substring(photo.lastIndexOf('/') + 1).trim();
        if (name.isEmpty() || name.indexOf("..") >= 0) {
            return null;
        }
        String uploadPath = request.getServletContext().getRealPath(UPLOAD_DIR);
        if (uploadPath != null) {
            File file = new File(uploadPath, name);
            if (file.isFile()) {
                return file;
            }
        }
        // 部署目录中找不到时，回退到项目源码目录里的 upload（本地开发环境）
        File localDir = resolveLocalUploadDir(uploadPath);
        if (localDir != null) {
            File file = new File(localDir, name);
            if (file.isFile()) {
                return file;
            }
        }
        return null;
    }

    // 把头像文件转成 data URL（base64），供多模态大模型识别图片内容
    private String toDataUrl(File file) throws IOException {
        String name = file.getName().toLowerCase();
        String mime;
        if (name.endsWith(".png")) {
            mime = "image/png";
        } else if (name.endsWith(".gif")) {
            mime = "image/gif";
        } else if (name.endsWith(".bmp")) {
            mime = "image/bmp";
        } else if (name.endsWith(".webp")) {
            mime = "image/webp";
        } else {
            mime = "image/jpeg";
        }
        byte[] bytes = Files.readAllBytes(file.toPath());
        if (bytes.length > 8 * 1024 * 1024) {
            throw new IOException("avatar too large");
        }
        return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    // 去掉首尾空格，身份证统一转大写
    private void normalizeDoctor(Doctor doctor) {
        if (doctor == null) {
            return;
        }
        if (doctor.getD_account() != null) doctor.setD_account(doctor.getD_account().trim());
        if (doctor.getD_pwd() != null) doctor.setD_pwd(doctor.getD_pwd().trim());
        if (doctor.getD_name() != null) doctor.setD_name(doctor.getD_name().trim());
        if (doctor.getPro_title() != null) doctor.setPro_title(doctor.getPro_title().trim());
        if (doctor.getGender() != null) doctor.setGender(doctor.getGender().trim());
        if (doctor.getPhone() != null) doctor.setPhone(doctor.getPhone().trim());
        if (doctor.getEmail() != null) doctor.setEmail(doctor.getEmail().trim());
        if (doctor.getId_card() != null) doctor.setId_card(doctor.getId_card().trim().toUpperCase());
    }

    /**
     * 医生信息的业务校验：非空 + 长度 + 格式 + 账号唯一。
     * excludeDId 为编辑时的当前医生编号（账号重复校验时排除自己），新增时传 null。
     * 返回 null 表示校验通过，否则返回提示文字。
     */
    private String validateDoctorInfo(Doctor doctor, Integer excludeDId) {
        if (doctor == null) {
            return "医生信息不能为空";
        }
        if (isBlank(doctor.getD_account())) {
            return "医生账号不能为空";
        }
        if (doctor.getD_account().length() < 6) {
            return "医生账号不得低于 6 位";
        }
        Doctor existing = doctorService.getDoctorByAcc(doctor.getD_account());
        if (existing != null && (excludeDId == null || !excludeDId.equals(existing.getD_id()))) {
            return "该账号已存在，请更换账号";
        }
        if (isBlank(doctor.getD_pwd())) {
            return "医生密码不能为空";
        }
        if (doctor.getD_pwd().length() < 6) {
            return "医生密码不得低于 6 位";
        }
        if (isBlank(doctor.getD_name()) || !doctor.getD_name().matches("^[\\u4e00-\\u9fa5]{2,}$")) {
            return "姓名至少 2 个汉字";
        }
        if (isBlank(doctor.getPro_title())
                || !doctor.getPro_title().matches("^(助理医师|住院医师|主治医师|副主任医师|主任医师)$")) {
            return "请选择医生职称";
        }
        if (isBlank(doctor.getGender()) || !("男".equals(doctor.getGender()) || "女".equals(doctor.getGender()))) {
            return "请选择性别";
        }
        if (doctor.getAge() == null || doctor.getAge() < 0 || doctor.getAge() > 150) {
            return "年龄不得低于 0 岁且不得超过 150 岁";
        }
        if (isBlank(doctor.getPhone()) || !doctor.getPhone().matches("^1[3-9]\\d{9}$")) {
            return "请输入正确的 11 位手机号码";
        }
        if (isBlank(doctor.getEmail())
                || !doctor.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "请输入正确的邮箱地址";
        }
        if (isBlank(doctor.getId_card()) || !isValidIdCard(doctor.getId_card())) {
            return "身份证号不合规，请检查后重新输入";
        }
        return null;
    }

    // 18 位身份证校验：格式 + 出生日期 + 最后一位校验码（GB 11643-1999）
    private boolean isValidIdCard(String idCard) {
        if (!idCard.matches("^\\d{17}[\\dXx]$")) {
            return false;
        }
        String birthday = idCard.substring(6, 14);
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
            sdf.setLenient(false);
            sdf.parse(birthday);
        } catch (java.text.ParseException e) {
            return false;
        }
        int[] weight = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        char[] checkCode = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idCard.charAt(i) - '0') * weight[i];
        }
        return checkCode[sum % 11] == Character.toUpperCase(idCard.charAt(17));
    }

    // 判断字符串是否为空（null 或只有空白字符）
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // 列表地址：无查询条件时不拼接 keyword 路径
    private String listUrl(Integer pageNum, String keyword) {
        return "/doctor/getDoctorPage/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 编辑页地址：同样保留查询条件
    private String editUrl(Integer d_id, Integer pageNum, String keyword) {
        return "/doctor/getDoctorById/" + d_id + "/" + pageNum + pathKeyword(keyword) + ".do";
    }

    // 把查询条件编码成路径片段（中文需要 URL 编码，空格用 %20 而不是 +）
    private String pathKeyword(String keyword) {
        if (isBlank(keyword)) {
            return "";
        }
        try {
            return "/" + java.net.URLEncoder.encode(keyword.trim(), "UTF-8").replace("+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            return "";
        }
    }

    // ==================== 医生管理：照片上传 ====================

    // 上传结果：成功时 path/target/localCopy 有值，失败时 error 有值
    private static class PhotoUpload {
        String path;
        File target;
        File localCopy;
        String error;
    }

    /**
     * 校验并保存上传的照片：保存到 webapp/upload，同时在项目源码目录留一份副本。
     */
    private PhotoUpload savePhoto(MultipartFile photofile, HttpServletRequest request) {
        PhotoUpload result = new PhotoUpload();
        if (photofile == null || photofile.isEmpty()) {
            result.error = "请选择个人照片";
            return result;
        }
        String originalName = photofile.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.lastIndexOf('.') > -1) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }
        if (!PHOTO_EXT.contains(ext)) {
            result.error = "照片只支持 jpg、jpeg、png、gif、bmp、webp 格式";
            return result;
        }
        String uploadPath = request.getServletContext().getRealPath(UPLOAD_DIR);
        if (uploadPath == null) {
            result.error = "上传目录不可用，请检查服务器部署方式";
            return result;
        }
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            result.error = "上传目录创建失败，请联系管理员";
            return result;
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File target = new File(dir, fileName);
        try {
            photofile.transferTo(target);
            result.path = UPLOAD_DIR + "/" + fileName;
            result.target = target;
            result.localCopy = copyToLocalProject(target, fileName, uploadPath);
        } catch (Exception e) {
            result.error = "照片上传失败，请重试";
        }
        return result;
    }

    // 新增/修改失败时删除刚上传的照片，避免留下垃圾文件
    private void deletePhoto(PhotoUpload upload) {
        if (upload == null) {
            return;
        }
        if (upload.target != null) {
            upload.target.delete();
        }
        if (upload.localCopy != null) {
            upload.localCopy.delete();
        }
    }

    // ==================== 本地项目文件夹副本 ====================

    /**
     * 把服务器上的照片复制一份到本地项目文件夹（默认 src/main/webapp/upload）。
     * 找不到项目目录时跳过，不影响注册——服务器上那份仍能正常访问。
     *
     * @return 项目里的副本文件；跳过或失败时返回 null
     */
    private File copyToLocalProject(File source, String fileName, String webRealPath) {
        File localDir = resolveLocalUploadDir(webRealPath);
        if (localDir == null) {
            System.out.println("[upload] 未定位到项目源目录，跳过本地副本：" + source.getAbsolutePath());
            return null;
        }
        try {
            File localFile = new File(localDir, fileName);
            // 部署目录本身就是源码目录时（例如直接部署 src/main/webapp），不必再复制一遍
            if (localFile.getAbsolutePath().equalsIgnoreCase(source.getAbsolutePath())) {
                return null;
            }
            if (!localDir.exists() && !localDir.mkdirs()) {
                System.out.println("[upload] 本地副本目录创建失败：" + localDir.getAbsolutePath());
                return null;
            }
            // commons-io 的复制，保留文件时间等属性
            FileUtils.copyFile(source, localFile);
            System.out.println("[upload] 本地副本已保存：" + localFile.getAbsolutePath());
            return localFile;
        } catch (Exception e) {
            System.out.println("[upload] 本地副本保存失败：" + e.getMessage());
            return null;
        }
    }

    /**
     * 定位本地项目文件夹里的 upload 目录。
     * 1) 优先用 upload.properties 里的 local.upload.dir（外部 Tomcat 部署时用这个）；
     * 2) 否则从部署真实路径反推：IDEA 内置 Tomcat 把应用部署到
     *    <项目根>/target/health_ssm/，截掉 /target/ 之后就是项目根。
     */
    private File resolveLocalUploadDir(String webRealPath) {
        if (CONFIGURED_LOCAL_DIR != null) {
            return new File(CONFIGURED_LOCAL_DIR);
        }
        if (webRealPath == null) {
            return null;
        }
        String path = webRealPath.replace('\\', '/');
        int idx = path.indexOf("/target/");
        if (idx > 0) {
            File projectRoot = new File(path.substring(0, idx));
            // 二次确认：项目根下确实有 src 目录，避免误判
            if (new File(projectRoot, "src").isDirectory()) {
                return new File(projectRoot, LOCAL_UPLOAD_SUB);
            }
        }
        return null;
    }
}
