package com.syh.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.syh.pojo.JkXinxi;
import com.syh.pojo.User;
import com.syh.service.AIDiagnosisService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * AI 健康诊断业务实现类
 * 通过 OpenAI 兼容的 chat/completions 接口调用大模型，对健康信息进行诊断并给出建议
 */
// @Service:在 Spring 容器中创建业务层对象，对象名为 aiDiagnosisService
@Service("aiDiagnosisService")
public class AIDiagnosisServiceImpl implements AIDiagnosisService {

    // 大模型的接口地址(OpenAI兼容的chat/completions接口):
    @Value("${ai.api.url}")
    private String apiUrl;

    // 大模型的密钥:
    @Value("${ai.api.key}")
    private String apiKey;

    // 大模型的名称:
    @Value("${ai.model}")
    private String model;

    // 请求的超时时间(毫秒):
    @Value("${ai.timeout}")
    private int timeout;

    // 系统提示词:规定大模型扮演的角色和回答要求:
    private static final String SYSTEM_PROMPT =
            "你是一名专业的健康管理医生。" +
                    "请根据用户提供的身高、体重、BMI、血压、" +
                    "心率等信息," + "给出健康评估、风险提示、" +
                    "饮食建议、运动建议和就医建议。" +
                    "要求:内容科学、通俗、可执行;" +
                    "使用纯文本分点表述,不要使用Markdown符号;" +
                    "不要给出确定性的疾病诊断,并提醒结果仅供参考、" +
                    "不能替代医生面诊。";

    // 调用大模型的处理方法:
    @Override
    public Map<String, Object> diagnosis(JkXinxi jk) {
        // 创建一个map集合作为最终模型返回的结果:
        Map<String, Object> result = new HashMap<>();
        // 声明了两个变量分别代表响应成功的内容和失败的留言:
        String content = "";
        String message = "";

        // 第一步：判断健康信息是否有效、是否配置了大模型接口地址和密钥
        if (jk == null) {
            message = "健康信息不存在，无法进行AI诊断。";
        } else if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI诊断功能。";
        } else {
            // 向大模型发送请求
            try {
                String reply = requestAi(buildPrompt(jk));
                if (isBlank(reply)) {
                    message = "大模型未返回诊断内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 把得到的响应结果存放到map集合中:
        // 是否调用了ai模型
        result.put("success", !isBlank(content));
        // AI诊断模板
        result.put("mode", "AI健康诊断");
        // AI诊断内容
        result.put("content", content);
        // AI诊断错误留言
        result.put("message", message);
        return result;
    }

    @Override
    public String jiSuanBMI(JkXinxi jk) {
        if (jk == null || isBlank(jk.getHeight()) || isBlank(jk.getWeight())) {
            return "";
        }
        try {
            // 统一换算单位:
            double heightInmeter = Double.parseDouble(jk.getHeight().trim()) / 100;
            if (heightInmeter <= 0) {
                return "";
            }
            // 计算BMI健康值:
            double bmi = Double.parseDouble(jk.getWeight().trim()) / (heightInmeter * heightInmeter);
            // 判断健康值的范围:
            if (bmi < 18.5) {
                return String.format("%.2f", bmi) + "(偏低)";
            } else if (bmi < 24) {
                return String.format("%.2f", bmi) + "(正常)";
            } else if (bmi < 25) {
                return String.format("%.2f", bmi) + "(偏高)";
            }
            return String.format("%.2f", bmi) + "(肥胖)";
        } catch (NumberFormatException e) {
            // 身高或体重不是合法数字时不做计算
            return "";
        }
    }

    /**
     * 调用AI大模型(OpenAI兼容的chat/completions接口),返回模型给出的健康评估内容
     * 整体流程:组装请求参数 -> 建立HTTP连接 -> 发送JSON请求体 -> 读取响应 -> 解析出回答文本
     *
     * @param prompt 用户提示词,即根据健康信息拼装的问题内容
     * @return 大模型返回的回答文本,解析不到时返回 null
     * @throws Exception 网络异常、HTTP状态码错误或响应格式异常时抛出,由上层捕获处理
     */
    private String requestAi(String prompt) throws Exception {
        //==================== 1.组装请求的大模型参数 ====================
        //系统消息:规定大模型的角色和回答风格(见 SYSTEM_PROMPT)
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", SYSTEM_PROMPT);
        //用户消息:本次要问的具体健康信息内容
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        //把系统消息和用户消息按顺序放入消息数组
        JSONArray messages = new JSONArray();
        messages.add(systemMessage);
        messages.add(userMessage);
        //请求体:包含模型名称、消息列表、随机性参数和是否流式返回
        JSONObject body = new JSONObject();
        body.put("model", model);//使用的模型名称
        body.put("messages", messages);//对话消息列表
        body.put("temperature", 0.4);//温度值越低回答越稳定,这里取0.4偏保守
        body.put("stream", false);//关闭流式输出,一次性返回完整结果

        //==================== 2.建立HTTP连接 ====================
        //根据配置的接口地址创建连接对象,并强制转换为HttpURLConnection
        HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl.trim()).openConnection();
        try {
            //请求方式:POST
            connection.setRequestMethod("POST");
            //连接超时和读取超时(毫秒),避免网络卡死长时间等待
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            //允许向服务端写出请求体
            connection.setDoOutput(true);
            //请求头:声明请求体为UTF-8编码的JSON
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            //请求头:携带密钥做身份认证(Bearer Token方式)
            connection.setRequestProperty("Authorization", "Bearer " + apiKey.trim());

            //==================== 3.发送请求体 ====================
            //把请求体对象转成JSON字符串,按UTF-8编码后写入输出流
            try (OutputStream outputStream = connection.getOutputStream()) {
                outputStream.write(body.toJSONString().getBytes(StandardCharsets.UTF_8));
                outputStream.flush();//强制刷新缓冲区,确保数据真正发出
            }

            //==================== 4.接收响应 ====================
            //获取HTTP状态码,用于判断请求是否成功
            int status = connection.getResponseCode();
            //2xx表示成功,读取正常输入流;否则读取错误流,便于把错误信息带出去
            InputStream inputStream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            //读取响应流中的全部内容并转成字符串
            String response = readAll(inputStream);
            //非2xx说明接口返回了错误(例如密钥无效、余额不足),直接把错误信息抛给上层
            if (status < 200 || status >= 300) {
                throw new RuntimeException("接口返回状态码" + status + "：" + response);
            }

            //==================== 5.解析响应,取出模型回答的内容 ====================
            //把响应字符串解析成JSON对象
            JSONObject json = JSON.parseObject(response);
            //取出choices数组(模型生成的结果列表)
            JSONArray choices = json == null ? null : json.getJSONArray("choices");
            //choices为空说明返回格式异常,抛出异常交给上层处理
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("返回结果中没有choices");
            }
            //取第一条结果的message节点,再取其中的content字段作为回答文本
            JSONObject message = choices.getJSONObject(0).getJSONObject("message");
            //message为空时返回null,避免空指针
            return message == null ? null : message.getString("content");
        } finally {
            //无论成功或失败,最后都要断开连接,释放网络资源
            connection.disconnect();
        }
    }

    //根据健康信息组装发送给大模型的提示词:
    private String buildPrompt(JkXinxi jk) {
        User user = jk.getUser();
        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下健康信息进行健康评估并给出建议:\n");
        sb.append("用户姓名: ").append(user == null || user.getName() == null ? "未知" : user.getName()).append("\n");
        sb.append("性别: ").append(user == null || user.getGender() == null ? "未知" : user.getGender()).append("\n");
        sb.append("年龄: ").append(user == null || user.getAge() == null ? "未知" : user.getAge() + "岁").append("\n");
        sb.append("身高: ").append(jk.getHeight()).append(" cm\n");
        sb.append("体重: ").append(jk.getWeight()).append(" kg\n");
        String bmi = jiSuanBMI(jk);
        if (!bmi.isEmpty()) {
            sb.append("BMI: ").append(bmi).append("\n");
        }
        sb.append("血压: ").append(jk.getBloodPressure()).append(" mmHg\n");
        sb.append("心率: ").append(jk.getHeartRate()).append(" 次/分\n");
        if (jk.getAddtime() != null) {
            sb.append("信息记录时间: ")
                    .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(jk.getAddtime())).append("\n");
        }
        sb.append("请输出健康评估、风险提示、饮食建议、运动建议、就医建议五部分内容。");
        return sb.toString();
    }

    /**
     * 读取输入流中的全部内容,并按UTF-8编码转换成字符串
     * 用于读取大模型接口返回的响应体
     *
     * @param inputStream 待读取的输入流(可为null)
     * @return 读取到的完整文本;输入流为null时返回空字符串
     * @throws IOException 读取流内容失败时抛出
     */
    private String readAll(InputStream inputStream) throws IOException {
        //输入流为空时直接返回空字符串,避免空指针
        if (inputStream == null) {
            return "";
        }
        //字节输出流:用于把每次读取到的字节累积暂存起来
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        //缓冲区:一次读取4096字节,减少频繁读流的次数
        byte[] buffer = new byte[4096];
        int length;
        //循环读取,直到流末尾(read方法返回-1表示没有更多数据)
        while ((length = inputStream.read(buffer)) != -1) {
            //只写出本次实际读取到的字节数(避免最后一次不足缓冲区的脏数据)
            byteArrayOutputStream.write(buffer, 0, length);
        }
        //读取完毕,关闭输入流释放资源
        inputStream.close();
        //把累积的字节数组按UTF-8编码转换成字符串返回
        return new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
    }

    // 判断字符串是否为 null 或只有空白字符
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
