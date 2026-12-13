package com.syh.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.syh.pojo.User;
import com.syh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import org.apache.commons.io.FileUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.UUID;

/**
 * 用户控制器
 * 1. 为“添加健康信息”模态框提供用户下拉列表的 AJAX 接口
 * 2. 用户注册：注册页跳转、账号重复验证、接收注册请求（含头像上传）
 */
@Controller
@RequestMapping("/user")
public class UserController {

    // 允许上传的头像后缀
    private static final List<String> PHOTO_EXT =
            Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp");

    // 头像保存目录（相对 webapp 根），对外访问路径是 /upload/文件名
    private static final String UPLOAD_DIR = "/upload";

    // 本地项目文件夹里的副本目录（相对项目根），保证工程里能看到上传的图片
    private static final String LOCAL_UPLOAD_SUB = "src/main/webapp/upload";

    // upload.properties 里手工指定的本地目录，为空则按部署路径自动推断
    private static final String CONFIGURED_LOCAL_DIR;

    static {
        String value = null;
        try (InputStream in = UserController.class.getClassLoader()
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
    private UserService userService;

    /**
     * 全查用户，返回 JSON 数组给页面下拉列表使用。
     * 只返回下拉列表需要的字段，避免把密码等敏感信息传到前端。
     */
    @GetMapping(value = "/getAllUser.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String getAllUser() {
        List<User> userList = userService.getAllUser();
        JSONArray array = new JSONArray();
        for (User user : userList) {
            JSONObject item = new JSONObject();
            item.put("uid", user.getUid());
            item.put("name", user.getName());
            item.put("account", user.getAccount());
            array.add(item);
        }
        return array.toJSONString();
    }

    // ==================== 用户注册 ====================

    /**
     * 打开用户注册页面。
     * JSP 放在 WEB-INF 下，浏览器不能直接访问，必须由控制器转发。
     */
    @GetMapping("/toZhuCe.do")
    public String toZhuCe() {
        return "u_zhuCe";
    }

    /**
     * 根据账户查询（Ajax），用于注册时的账号重复验证。
     * 页面在账号输入框失焦时调用，实时提示“可以使用 / 已被注册”，
     * 提交注册前也会再调一次，避免用户绕过检测。
     */
    @GetMapping(value = "/getUserByAcc.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String getUserByAcc(@RequestParam(value = "account", required = false) String account) {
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
        boolean exists = userService.getUserByAcc(account.trim()) != null;
        result.put("exists", exists);
        result.put("msg", exists ? "该账号已注册，请更换账号" : "账号可以使用");
        return result.toJSONString();
    }

    /**
     * 接收注册请求（Ajax + multipart/form-data），返回 JSON。
     * 表单里的普通字段（account、pwd、name……）自动封装成 User 对象；
     * 头像文件用 MultipartFile 接收，由 springmvc.xml 里的
     * CommonsMultipartResolver 负责解析。
     */
    @PostMapping(value = "/register.do", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public String register(User user,
                           @RequestParam(value = "id_card", required = false) String idCard,
                           @RequestParam(value = "photofile", required = false) MultipartFile photofile,
                           HttpServletRequest request) {
        JSONObject result = new JSONObject();

        // 表单里身份证的 name 是 id_card，与实体属性 idCard 不同名，手动补上
        user.setIdCard(idCard);

        // 1.先查账号是否重复，重复就不必浪费一次文件上传
        if (user.getAccount() != null
                && userService.getUserByAcc(user.getAccount()) != null) {
            result.put("success", false);
            result.put("msg", "该账号已注册，请更换账号");
            return result.toJSONString();
        }

        // 2.处理头像上传
        if (photofile == null || photofile.isEmpty()) {
            result.put("success", false);
            result.put("msg", "请选择头像图片");
            return result.toJSONString();
        }
        String originalName = photofile.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.lastIndexOf('.') > -1) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }
        if (!PHOTO_EXT.contains(ext)) {
            result.put("success", false);
            result.put("msg", "头像只支持 jpg、jpeg、png、gif、bmp、webp 格式");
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
            user.setPhoto(UPLOAD_DIR + "/" + fileName);
            // 再往本地项目文件夹（src/main/webapp/upload）存一份副本
            localCopy = copyToLocalProject(target, fileName, uploadPath);
        } catch (Exception e) {
            result.put("success", false);
            result.put("msg", "头像上传失败，请重试");
            return result.toJSONString();
        }

        // 3.调用注册业务，业务层统一做长度/格式/账号重复等校验
        String error = userService.register(user);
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

    // ==================== 本地项目文件夹副本 ====================

    /**
     * 把服务器上的头像复制一份到本地项目文件夹（默认 src/main/webapp/upload）。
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
