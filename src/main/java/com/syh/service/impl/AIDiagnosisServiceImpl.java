package com.syh.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.syh.pojo.Doctor;
import com.syh.pojo.EatRecord;
import com.syh.pojo.JkPinggu;
import com.syh.pojo.JkXinxi;
import com.syh.pojo.Message;
import com.syh.pojo.SportRecord;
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
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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

    // 面相分析的系统提示词:规定大模型只根据头像中可见的面部特征做文化/娱乐向分析
    private static final String FACE_SYSTEM_PROMPT =
            "你是一名专业的人脸特征分析顾问,熟悉中国传统面相文化。" +
                    "请根据用户提供的头像照片,从面部轮廓、额头、眉毛、眼睛、鼻子、嘴型、下巴和整体神态等可见特征出发," +
                    "给出面相分析,内容包括:整体印象、性格倾向、人际沟通风格、做事与事业特点、健康作息提醒和综合建议。" +
                    "要求:只依据图片中可见的面部特征进行描述,不猜测真实身份,不给出具体年龄,不做疾病诊断;" +
                    "用语客观、友善、积极,不出现歧视或绝对化断言;" +
                    "明确提醒面相分析属于传统文化和娱乐参考,不具科学依据,不能替代医学、心理学或专业判断;" +
                    "使用纯文本分点表述,不要使用Markdown符号;总字数控制在400-600字。" +
                    "如果图片中没有清晰可辨的人脸,请直接说明无法进行面相分析及原因。";

    // 患者状态分析的系统提示词:根据健康信息、饮食记录和运动记录综合评估患者状态
    private static final String PATIENT_SYSTEM_PROMPT =
            "你是一名专业的健康管理医生和全科慢病管理顾问。" +
                    "请根据用户的基本信息、多条健康信息(身高、体重、BMI、血压、心率)、" +
                    "饮食记录(早餐、午餐、晚餐)和运动记录(锻炼项目、时长、内容)," +
                    "综合评估该患者当前的健康状态,输出:整体状态评估、健康指标分析、" +
                    "饮食情况分析、运动情况分析、风险提示和改善建议。" +
                    "要求:结论必须结合给出的具体数据,指出指标的变化趋势和异常项;" +
                    "记录缺失或过少时如实说明,不要编造不存在的数据;" +
                    "内容科学、通俗、可执行;使用纯文本分点表述,不要使用Markdown符号;" +
                    "不要给出确定性的疾病诊断,并提醒结果仅供参考、不能替代医生面诊。";

    // 患者状态分析时，提示词里每类记录最多带入的条数（最近的在最前面）
    private static final int HEALTH_PROMPT_LIMIT = 5;
    private static final int EAT_PROMPT_LIMIT = 7;
    private static final int SPORT_PROMPT_LIMIT = 7;

    // 医生工作分析的系统提示词:根据医生做出的健康评估和回复的问答记录评估其工作情况
    private static final String DOCTOR_WORK_SYSTEM_PROMPT =
            "你是一名医院医疗质量管理和全科医学顾问。" +
                    "请根据医生的基本信息、该医生做出的健康评估记录(健康状态、诊断报告、分析)" +
                    "和该医生回复过的用户问答记录(提问内容、回复内容、回复时间)," +
                    "分析该医生的工作情况,输出:整体工作概况、健康评估情况分析、" +
                    "问答回复情况分析、存在不足与风险提示和改进建议。" +
                    "要求:结论必须结合给出的具体记录和数据进行归纳,例如健康状态分布、" +
                    "评估与回复的针对性、规范性和完整性;" +
                    "记录缺失或过少时如实说明,不要编造不存在的记录;" +
                    "内容客观、专业、可执行,对事不对人;使用纯文本分点表述,不要使用Markdown符号;" +
                    "不要对用户做出确定性的疾病诊断,并提醒分析结果仅供参考、不能替代医院质控和面诊。";

    // 医生工作分析时，提示词里每类记录最多带入的条数（最近的在最前面）
    private static final int PINGGU_PROMPT_LIMIT = 5;
    private static final int MESSAGE_PROMPT_LIMIT = 7;

    // 饮食记录AI分析的系统提示词:根据一条饮食记录和近期其他饮食记录评估膳食结构
    private static final String EAT_SYSTEM_PROMPT =
            "你是一名专业的注册营养师和膳食健康管理顾问。" +
                    "请根据用户的基本信息和一条饮食记录(早餐、午餐、晚餐)以及近期其他饮食记录," +
                    "分析该条饮食记录的膳食结构合理性与健康影响,输出:本记录三餐概况、" +
                    "营养搭配评估、饮食问题与健康风险、改进建议。" +
                    "要求:结论必须结合记录中出现的具体食物,说明主食、蛋白质、蔬菜水果、油脂盐糖等的搭配情况;" +
                    "记录缺失或描述过少时如实说明,不要编造未提及的食物或份量;" +
                    "建议要具体、可执行、贴近日常饮食;使用纯文本分点表述,不要使用Markdown符号;" +
                    "不要给出确定性的疾病诊断,并提醒结果仅供参考、不能替代医生或营养师面诊;" +
                    "总字数控制在400-700字。";

    // 饮食记录AI分析时，提示词里最多带入的近期其他饮食记录条数（最近的在最前面）
    private static final int EAT_HISTORY_PROMPT_LIMIT = 5;

    // 运动记录AI分析的系统提示词:根据一条运动记录和近期其他运动记录评估运动安排是否合理
    private static final String SPORT_SYSTEM_PROMPT =
            "你是一名专业的运动医学与健康管理顾问。" +
                    "请根据用户的基本信息和一条运动记录(锻炼项目、锻炼时长、锻炼内容)以及近期其他运动记录," +
                    "分析该条运动记录的运动量合理性与健康影响,输出:本次运动概况、" +
                    "运动量与强度评估、运动方式与安全性评估、运动问题与健康风险、改进建议。" +
                    "要求:结论必须结合记录中出现的具体锻炼项目、时长和内容,说明有氧、力量、柔韧等类型的搭配情况;" +
                    "记录缺失或描述过少时如实说明,不要编造未提及的项目或时长;" +
                    "建议要具体、可执行、贴近日常锻炼,并考虑用户的性别和年龄;" +
                    "使用纯文本分点表述,不要使用Markdown符号;" +
                    "不要给出确定性的疾病诊断,并提醒结果仅供参考、不能替代医生或运动专业人士面诊;" +
                    "总字数控制在400-700字。";

    // 运动记录AI分析时，提示词里最多带入的近期其他运动记录条数（最近的在最前面）
    private static final int SPORT_HISTORY_PROMPT_LIMIT = 5;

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
                String reply = requestAi(buildPrompt(jk), null, SYSTEM_PROMPT);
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
     * 调用多模态大模型对用户头像做面相分析
     */
    @Override
    public Map<String, Object> faceAnalysis(User user, String photoDataUrl) {
        if (user == null) {
            return faceFail("用户不存在，无法进行AI面相分析。");
        }
        return doFaceAnalysis(buildFacePrompt(user), photoDataUrl, "该用户暂无可用头像，无法进行面相分析。");
    }

    /**
     * 调用多模态大模型对医生头像做面相分析
     */
    @Override
    public Map<String, Object> faceAnalysis(Doctor doctor, String photoDataUrl) {
        if (doctor == null) {
            return faceFail("医生不存在，无法进行AI面相分析。");
        }
        return doFaceAnalysis(buildFacePrompt(doctor), photoDataUrl, "该医生暂无可用头像，无法进行面相分析。");
    }

    // 面相分析通用处理：校验配置与头像 -> 发送“文字+图片”请求 -> 组装返回结果
    private Map<String, Object> doFaceAnalysis(String prompt, String photoDataUrl, String noPhotoMsg) {
        Map<String, Object> result = new HashMap<String, Object>();
        String content = "";
        String message = "";

        // 第一步：判断头像和大模型配置是否有效
        if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI面相分析功能。";
        } else if (isBlank(photoDataUrl)) {
            message = noPhotoMsg;
        } else {
            // 向大模型发送“文字+图片”请求
            try {
                String reply = requestAi(prompt, photoDataUrl, FACE_SYSTEM_PROMPT);
                if (isBlank(reply)) {
                    message = "大模型未返回面相分析内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 是否成功、分析模式、分析内容、提示或错误信息
        result.put("success", !isBlank(content));
        result.put("mode", "AI面相分析");
        result.put("content", content);
        result.put("message", message);
        return result;
    }

    // 面相分析前置校验失败时的返回结果
    private Map<String, Object> faceFail(String message) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("success", false);
        result.put("mode", "AI面相分析");
        result.put("content", "");
        result.put("message", message);
        return result;
    }

    /**
     * 根据用户的健康信息、饮食记录和运动记录，调用大模型综合评估患者当前状态
     */
    @Override
    public Map<String, Object> patientAnalysis(User user, List<JkXinxi> healthList,
                                               List<EatRecord> eatList, List<SportRecord> sportList) {
        Map<String, Object> result = new HashMap<String, Object>();
        String content = "";
        String message = "";

        boolean hasHealth = healthList != null && !healthList.isEmpty();
        boolean hasEat = eatList != null && !eatList.isEmpty();
        boolean hasSport = sportList != null && !sportList.isEmpty();

        // 第一步：判断用户、数据和大模型配置是否有效
        if (user == null) {
            message = "用户不存在，无法进行AI患者状态分析。";
        } else if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI患者状态分析功能。";
        } else if (!hasHealth && !hasEat && !hasSport) {
            message = "该用户暂无健康信息、饮食记录和运动记录，无法进行患者状态分析。";
        } else {
            // 向大模型发送纯文本请求
            try {
                String reply = requestAi(buildPatientPrompt(user, healthList, eatList, sportList),
                        null, PATIENT_SYSTEM_PROMPT);
                if (isBlank(reply)) {
                    message = "大模型未返回患者状态分析内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 是否成功、分析模式、分析内容、提示或错误信息
        result.put("success", !isBlank(content));
        result.put("mode", "AI患者状态分析");
        result.put("content", content);
        result.put("message", message);
        return result;
    }

    /**
     * 根据医生做出的健康评估记录和回复过的问答记录，调用大模型分析该医生的工作情况
     */
    @Override
    public Map<String, Object> doctorWorkAnalysis(Doctor doctor, List<JkPinggu> pingguList,
                                                  List<Message> messageList) {
        Map<String, Object> result = new HashMap<String, Object>();
        String content = "";
        String message = "";

        boolean hasPinggu = pingguList != null && !pingguList.isEmpty();
        boolean hasMessage = messageList != null && !messageList.isEmpty();

        // 第一步：判断医生、记录和大模型配置是否有效
        if (doctor == null) {
            message = "医生不存在，无法进行AI医生工作分析。";
        } else if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI医生工作分析功能。";
        } else if (!hasPinggu && !hasMessage) {
            message = "该医生暂无健康评估记录和问答回复记录，无法进行医生工作分析。";
        } else {
            // 向大模型发送纯文本请求
            try {
                String reply = requestAi(buildDoctorWorkPrompt(doctor, pingguList, messageList),
                        null, DOCTOR_WORK_SYSTEM_PROMPT);
                if (isBlank(reply)) {
                    message = "大模型未返回医生工作分析内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 是否成功、分析模式、分析内容、提示或错误信息
        result.put("success", !isBlank(content));
        result.put("mode", "AI医生工作分析");
        result.put("content", content);
        result.put("message", message);
        return result;
    }

    /**
     * 根据单条饮食记录（并结合该用户近期其他饮食记录），调用大模型分析饮食健康状况
     */
    @Override
    public Map<String, Object> eatAnalysis(EatRecord record, User user, List<EatRecord> userEatList) {
        Map<String, Object> result = new HashMap<String, Object>();
        String content = "";
        String message = "";

        // 排除当前记录后，该用户还有多少条其他饮食记录
        int otherCount = countOtherEatRecords(record, userEatList);

        // 第一步：判断记录、大模型配置和记录内容是否有效
        if (record == null) {
            message = "饮食记录不存在，无法进行AI饮食分析。";
        } else if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI饮食分析功能。";
        } else if (isBlank(record.getBreakfast()) && isBlank(record.getLunch()) && isBlank(record.getDinner())) {
            message = "该饮食记录的早餐、午餐、晚餐均为空，无法进行AI饮食分析。";
        } else {
            // 向大模型发送纯文本请求
            try {
                String reply = requestAi(buildEatPrompt(record, user, userEatList),
                        null, EAT_SYSTEM_PROMPT);
                if (isBlank(reply)) {
                    message = "大模型未返回饮食分析内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 是否成功、分析模式、分析内容、提示或错误信息
        result.put("success", !isBlank(content));
        result.put("mode", "AI饮食分析");
        result.put("content", content);
        result.put("message", message);
        return result;
    }

    // 统计该用户除当前记录外的其他饮食记录条数
    private int countOtherEatRecords(EatRecord current, List<EatRecord> userEatList) {
        if (userEatList == null || userEatList.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (EatRecord r : userEatList) {
            if (r == null) {
                continue;
            }
            if (current == null || current.getId() == null || !current.getId().equals(r.getId())) {
                count++;
            }
        }
        return count;
    }

    // 根据本条饮食记录、用户基本信息和近期其他饮食记录组装提示词
    private String buildEatPrompt(EatRecord record, User user, List<EatRecord> userEatList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        // 用户信息优先取传入的 user，没有时回退到记录里关联的 user
        User info = user != null ? user : record.getUser();

        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下用户信息和饮食记录，分析这条饮食记录的膳食结构是否合理，并给出改进建议:\n");

        // 用户基本信息
        sb.append("\n【用户基本信息】\n");
        sb.append("姓名: ").append(info == null || isBlank(info.getName()) ? "未知" : info.getName()).append("\n");
        sb.append("性别: ").append(info == null || isBlank(info.getGender()) ? "未知" : info.getGender()).append("\n");
        sb.append("年龄: ").append(info == null || info.getAge() == null ? "未知" : info.getAge() + "岁").append("\n");

        // 当前这条饮食记录
        sb.append("\n【本次饮食记录】\n");
        sb.append("记录编号: ").append(record.getId() == null ? "未知" : record.getId()).append("\n");
        sb.append("记录时间: ")
                .append(record.getAddtime() == null ? "未知" : sdf.format(record.getAddtime())).append("\n");
        sb.append("早餐: ").append(safe(record.getBreakfast(), "未填")).append("\n");
        sb.append("午餐: ").append(safe(record.getLunch(), "未填")).append("\n");
        sb.append("晚餐: ").append(safe(record.getDinner(), "未填")).append("\n");

        // 该用户近期的其他饮食记录（最多取最近 EAT_HISTORY_PROMPT_LIMIT 条）
        int otherCount = countOtherEatRecords(record, userEatList);
        sb.append("\n【该用户近期其他饮食记录】共 ").append(otherCount).append(" 条");
        if (otherCount == 0) {
            sb.append("（暂无记录）\n");
        } else {
            sb.append("，以下为最近 ").append(Math.min(otherCount, EAT_HISTORY_PROMPT_LIMIT)).append(" 条:\n");
            int added = 0;
            for (EatRecord r : userEatList) {
                if (r == null) {
                    continue;
                }
                if (record.getId() != null && record.getId().equals(r.getId())) {
                    continue;
                }
                if (added >= EAT_HISTORY_PROMPT_LIMIT) {
                    break;
                }
                added++;
                sb.append("第").append(added).append("条 日期: ")
                        .append(r.getAddtime() == null ? "未知" : sdf.format(r.getAddtime()));
                sb.append("，早餐: ").append(safe(r.getBreakfast(), "未填"));
                sb.append("，午餐: ").append(safe(r.getLunch(), "未填"));
                sb.append("，晚餐: ").append(safe(r.getDinner(), "未填")).append("\n");
            }
        }

        // 输出要求
        sb.append("\n请结合以上信息，对本次饮食记录进行分析，按以下部分输出:\n");
        sb.append("1. 本记录三餐概况（食物种类、大致份量、是否规律）\n");
        sb.append("2. 营养搭配评估（主食、蛋白质、蔬菜水果、油脂盐糖等）\n");
        sb.append("3. 饮食问题与健康风险\n");
        sb.append("4. 改进建议（具体、可执行，可结合近期其他饮食记录给出调整思路）\n");
        sb.append("要求:结论要结合具体食物，信息缺失时请注明，不要编造未提及的食物，不要给出确定性诊断。");
        return sb.toString();
    }

    /**
     * 根据单条运动记录（并结合该用户近期其他运动记录），调用大模型分析运动安排是否合理
     */
    @Override
    public Map<String, Object> sportAnalysis(SportRecord record, User user, List<SportRecord> userSportList) {
        Map<String, Object> result = new HashMap<String, Object>();
        String content = "";
        String message = "";

        // 排除当前记录后，该用户还有多少条其他运动记录
        int otherCount = countOtherSportRecords(record, userSportList);

        // 第一步：判断记录、大模型配置和记录内容是否有效
        if (record == null) {
            message = "运动记录不存在，无法进行AI运动分析。";
        } else if (isBlank(apiUrl) || isBlank(apiKey)) {
            message = "尚未配置AI大模型的接口地址和密钥(ai.properties),不能使用AI运动分析功能。";
        } else if (isBlank(record.getExerciseEvent()) && isBlank(record.getExerciseDuration())
                && isBlank(record.getExerciseContent())) {
            message = "该运动记录的锻炼项目、锻炼时长、锻炼内容均为空，无法进行AI运动分析。";
        } else {
            // 向大模型发送纯文本请求
            try {
                String reply = requestAi(buildSportPrompt(record, user, userSportList),
                        null, SPORT_SYSTEM_PROMPT);
                if (isBlank(reply)) {
                    message = "大模型未返回运动分析内容，请稍后重试。";
                } else {
                    content = reply;
                }
            } catch (Exception e) {
                message = "大模型响应失败：" + (isBlank(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage());
            }
        }

        // 是否成功、分析模式、分析内容、提示或错误信息
        result.put("success", !isBlank(content));
        result.put("mode", "AI运动分析");
        result.put("content", content);
        result.put("message", message);
        return result;
    }

    // 统计该用户除当前记录外的其他运动记录条数
    private int countOtherSportRecords(SportRecord current, List<SportRecord> userSportList) {
        if (userSportList == null || userSportList.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (SportRecord r : userSportList) {
            if (r == null) {
                continue;
            }
            if (current == null || current.getId() == null || !current.getId().equals(r.getId())) {
                count++;
            }
        }
        return count;
    }

    // 根据本条运动记录、用户基本信息和近期其他运动记录组装提示词
    private String buildSportPrompt(SportRecord record, User user, List<SportRecord> userSportList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        // 用户信息优先取传入的 user，没有时回退到记录里关联的 user
        User info = user != null ? user : record.getUser();

        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下用户信息和运动记录，分析这条运动记录的运动量是否合理，并给出改进建议:\n");

        // 用户基本信息
        sb.append("\n【用户基本信息】\n");
        sb.append("姓名: ").append(info == null || isBlank(info.getName()) ? "未知" : info.getName()).append("\n");
        sb.append("性别: ").append(info == null || isBlank(info.getGender()) ? "未知" : info.getGender()).append("\n");
        sb.append("年龄: ").append(info == null || info.getAge() == null ? "未知" : info.getAge() + "岁").append("\n");

        // 当前这条运动记录
        sb.append("\n【本次运动记录】\n");
        sb.append("记录编号: ").append(record.getId() == null ? "未知" : record.getId()).append("\n");
        sb.append("记录时间: ")
                .append(record.getAddtime() == null ? "未知" : sdf.format(record.getAddtime())).append("\n");
        sb.append("锻炼项目: ").append(safe(record.getExerciseEvent(), "未填")).append("\n");
        sb.append("锻炼时长: ").append(safe(record.getExerciseDuration(), "未填")).append("\n");
        sb.append("锻炼内容: ").append(safe(record.getExerciseContent(), "未填")).append("\n");

        // 该用户近期的其他运动记录（最多取最近 SPORT_HISTORY_PROMPT_LIMIT 条）
        int otherCount = countOtherSportRecords(record, userSportList);
        sb.append("\n【该用户近期其他运动记录】共 ").append(otherCount).append(" 条");
        if (otherCount == 0) {
            sb.append("（暂无记录）\n");
        } else {
            sb.append("，以下为最近 ").append(Math.min(otherCount, SPORT_HISTORY_PROMPT_LIMIT)).append(" 条:\n");
            int added = 0;
            for (SportRecord r : userSportList) {
                if (r == null) {
                    continue;
                }
                if (record.getId() != null && record.getId().equals(r.getId())) {
                    continue;
                }
                if (added >= SPORT_HISTORY_PROMPT_LIMIT) {
                    break;
                }
                added++;
                sb.append("第").append(added).append("条 日期: ")
                        .append(r.getAddtime() == null ? "未知" : sdf.format(r.getAddtime()));
                sb.append("，锻炼项目: ").append(safe(r.getExerciseEvent(), "未填"));
                sb.append("，锻炼时长: ").append(safe(r.getExerciseDuration(), "未填"));
                sb.append("，锻炼内容: ").append(safe(r.getExerciseContent(), "未填")).append("\n");
            }
        }

        // 输出要求
        sb.append("\n请结合以上信息，对本次运动记录进行分析，按以下部分输出:\n");
        sb.append("1. 本次运动概况（项目类型、时长、强度、是否规律）\n");
        sb.append("2. 运动量与强度评估（是否达到合理运动量，有氧/力量/柔韧等类型的搭配）\n");
        sb.append("3. 运动方式与安全性评估（动作、时长、频率、热身与拉伸等）\n");
        sb.append("4. 运动问题与健康风险\n");
        sb.append("5. 改进建议（具体、可执行，可结合近期其他运动记录给出调整思路）\n");
        sb.append("要求:结论要结合具体项目、时长和内容，信息缺失时请注明，不要编造未提及的项目或时长，不要给出确定性诊断。");
        return sb.toString();
    }

    // 根据医生的基本信息、健康评估记录和问答回复记录组装提示词
    private String buildDoctorWorkPrompt(Doctor doctor, List<JkPinggu> pingguList,
                                         List<Message> messageList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<JkPinggu> pinggu = pingguList == null ? Collections.<JkPinggu>emptyList() : pingguList;
        List<Message> messages = messageList == null ? Collections.<Message>emptyList() : messageList;

        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下医生的基本信息、其做出的健康评估记录和回复过的问答记录，分析该医生的工作情况:\n");

        // 医生基本信息
        sb.append("\n【医生基本信息】\n");
        sb.append("姓名: ").append(isBlank(doctor.getD_name()) ? "未知" : doctor.getD_name()).append("\n");
        sb.append("职称: ").append(isBlank(doctor.getPro_title()) ? "未知" : doctor.getPro_title()).append("\n");
        sb.append("性别: ").append(isBlank(doctor.getGender()) ? "未知" : doctor.getGender()).append("\n");
        sb.append("年龄: ").append(doctor.getAge() == null ? "未知" : doctor.getAge() + "岁").append("\n");

        // 健康评估记录（最多取最近 PINGGU_PROMPT_LIMIT 条）
        sb.append("\n【健康评估记录】共 ").append(pinggu.size()).append(" 条");
        if (pinggu.isEmpty()) {
            sb.append("（暂无记录）\n");
        } else {
            int limit = Math.min(pinggu.size(), PINGGU_PROMPT_LIMIT);
            sb.append("，以下为最近 ").append(limit).append(" 条:\n");
            for (int i = 0; i < limit; i++) {
                JkPinggu pg = pinggu.get(i);
                String userName = (pg.getUser() == null) ? null : pg.getUser().getName();
                sb.append("第").append(i + 1).append("条 用户: ").append(safe(userName, "未知"));
                sb.append("，记录时间: ")
                        .append(pg.getRecord_time() == null ? "未知" : sdf.format(pg.getRecord_time()));
                sb.append("，健康状态: ").append(safe(pg.getPhysical_state(), "未填"));
                sb.append("，诊断报告: ").append(safe(pg.getDiagnostic_report(), "未填"));
                sb.append("，分析: ").append(safe(pg.getAnalyse(), "未填")).append("\n");
            }
        }

        // 问答回复记录（最多取最近 MESSAGE_PROMPT_LIMIT 条）
        sb.append("\n【问答回复记录】共 ").append(messages.size()).append(" 条");
        if (messages.isEmpty()) {
            sb.append("（暂无记录）\n");
        } else {
            int limit = Math.min(messages.size(), MESSAGE_PROMPT_LIMIT);
            sb.append("，以下为最近 ").append(limit).append(" 条:\n");
            for (int i = 0; i < limit; i++) {
                Message msg = messages.get(i);
                String userName = (msg.getUser() == null) ? null : msg.getUser().getName();
                sb.append("第").append(i + 1).append("条 用户: ").append(safe(userName, "未知"));
                sb.append("，提问时间: ")
                        .append(msg.getAddtime() == null ? "未知" : sdf.format(msg.getAddtime()));
                sb.append("，提问: ").append(safe(msg.getAsk(), "未填"));
                sb.append("，回复: ").append(safe(msg.getReply(), "未填"));
                sb.append("，回复时间: ")
                        .append(msg.getUpdatetime() == null ? "未知" : sdf.format(msg.getUpdatetime())).append("\n");
            }
        }

        // 输出要求
        sb.append("\n请综合以上记录，对该医生的工作情况进行分析，按以下部分输出:\n");
        sb.append("1. 整体工作概况（评估与问答回复的总量、涉及用户数）\n");
        sb.append("2. 健康评估情况分析（健康状态分布、诊断报告与分析的针对性、规范性、完整性）\n");
        sb.append("3. 问答回复情况分析（回复内容的针对性、专业性、完整性以及提问与回复时间的间隔）\n");
        sb.append("4. 存在不足与风险提示\n");
        sb.append("5. 改进建议\n");
        sb.append("要求:结论要结合具体记录，记录缺失时请注明，不要编造记录，不要对用户给出确定性诊断。");
        return sb.toString();
    }

    // 根据用户的基本信息、健康信息、饮食记录和运动记录组装提示词
    private String buildPatientPrompt(User user, List<JkXinxi> healthList,
                                      List<EatRecord> eatList, List<SportRecord> sportList) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<JkXinxi> health = healthList == null ? Collections.<JkXinxi>emptyList() : healthList;
        List<EatRecord> eat = eatList == null ? Collections.<EatRecord>emptyList() : eatList;
        List<SportRecord> sport = sportList == null ? Collections.<SportRecord>emptyList() : sportList;

        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下用户的基本信息、健康信息、饮食记录和运动记录，综合分析该患者当前的健康状态:\n");

        // 基本信息
        sb.append("\n【基本信息】\n");
        sb.append("姓名: ").append(isBlank(user.getName()) ? "未知" : user.getName()).append("\n");
        sb.append("性别: ").append(isBlank(user.getGender()) ? "未知" : user.getGender()).append("\n");
        sb.append("年龄: ").append(user.getAge() == null ? "未知" : user.getAge() + "岁").append("\n");

        // 健康信息（最多取最近 HEALTH_PROMPT_LIMIT 条）
        sb.append("\n【健康信息】共 ").append(health.size()).append(" 条");
        if (health.isEmpty()) {
            sb.append("（暂无记录）\n");
        } else {
            int limit = Math.min(health.size(), HEALTH_PROMPT_LIMIT);
            sb.append("，以下为最近 ").append(limit).append(" 条:\n");
            for (int i = 0; i < limit; i++) {
                JkXinxi jk = health.get(i);
                sb.append("第").append(i + 1).append("条 记录时间: ")
                        .append(safe(jk.getAddtime() == null ? null : sdf.format(jk.getAddtime()), "未知"));
                sb.append("，身高: ").append(safe(jk.getHeight(), "未填")).append(" cm");
                sb.append("，体重: ").append(safe(jk.getWeight(), "未填")).append(" kg");
                String bmi = jiSuanBMI(jk);
                if (!bmi.isEmpty()) {
                    sb.append("，BMI: ").append(bmi);
                }
                sb.append("，血压: ").append(safe(jk.getBloodPressure(), "未填")).append(" mmHg");
                sb.append("，心率: ").append(safe(jk.getHeartRate(), "未填")).append(" 次/分\n");
            }
        }

        // 饮食记录（最多取最近 EAT_PROMPT_LIMIT 条）
        sb.append("\n【饮食记录】共 ").append(eat.size()).append(" 条");
        if (eat.isEmpty()) {
            sb.append("（暂无记录）\n");
        } else {
            int limit = Math.min(eat.size(), EAT_PROMPT_LIMIT);
            sb.append("，以下为最近 ").append(limit).append(" 条:\n");
            for (int i = 0; i < limit; i++) {
                EatRecord er = eat.get(i);
                sb.append("第").append(i + 1).append("条 日期: ")
                        .append(er.getAddtime() == null ? "未知" : sdf.format(er.getAddtime()));
                sb.append("，早餐: ").append(safe(er.getBreakfast(), "未填"));
                sb.append("，午餐: ").append(safe(er.getLunch(), "未填"));
                sb.append("，晚餐: ").append(safe(er.getDinner(), "未填")).append("\n");
            }
        }

        // 运动记录（最多取最近 SPORT_PROMPT_LIMIT 条）
        sb.append("\n【运动记录】共 ").append(sport.size()).append(" 条");
        if (sport.isEmpty()) {
            sb.append("（暂无记录）\n");
        } else {
            int limit = Math.min(sport.size(), SPORT_PROMPT_LIMIT);
            sb.append("，以下为最近 ").append(limit).append(" 条:\n");
            for (int i = 0; i < limit; i++) {
                SportRecord sr = sport.get(i);
                sb.append("第").append(i + 1).append("条 日期: ")
                        .append(sr.getAddtime() == null ? "未知" : sdf.format(sr.getAddtime()));
                sb.append("，锻炼项目: ").append(safe(sr.getExerciseEvent(), "未填"));
                sb.append("，锻炼时长: ").append(safe(sr.getExerciseDuration(), "未填"));
                sb.append("，锻炼内容: ").append(safe(sr.getExerciseContent(), "未填")).append("\n");
            }
        }

        // 输出要求
        sb.append("\n请综合以上数据，对患者当前整体状态进行分析，按以下部分输出:\n");
        sb.append("1. 整体状态评估\n");
        sb.append("2. 健康指标分析（身高、体重、BMI、血压、心率的变化与异常）\n");
        sb.append("3. 饮食情况分析（营养搭配、规律性、存在的问题）\n");
        sb.append("4. 运动情况分析（运动量、频率、方式是否合理）\n");
        sb.append("5. 风险提示\n");
        sb.append("6. 改善建议（饮食、运动、作息、复查）\n");
        sb.append("要求:结论要结合具体数据，数据缺失时请注明，不要编造数据，不要给出确定性诊断。");
        return sb.toString();
    }

    // 字符串为空时返回默认值，否则返回去掉首尾空格后的内容
    private String safe(String value, String defaultVal) {
        return isBlank(value) ? defaultVal : value.trim();
    }

    /**
     * 调用AI大模型(OpenAI兼容的chat/completions接口),返回模型给出的健康评估内容
     * 整体流程:组装请求参数 -> 建立HTTP连接 -> 发送JSON请求体 -> 读取响应 -> 解析出回答文本
     *
     * @param prompt       用户提示词,即根据健康信息拼装的问题内容
     * @param imageDataUrl 图片的 data URL（data:image/xxx;base64,...）；为 null 时只发送纯文本
     * @param systemPrompt 系统提示词（规定模型扮演的角色和回答要求）
     * @return 大模型返回的回答文本,解析不到时返回 null
     * @throws Exception 网络异常、HTTP状态码错误或响应格式异常时抛出,由上层捕获处理
     */
    private String requestAi(String prompt, String imageDataUrl, String systemPrompt) throws Exception {
        //==================== 1.组装请求的大模型参数 ====================
        //系统消息:规定大模型的角色和回答风格
        JSONObject systemMessage = new JSONObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        //用户消息:本次要问的具体内容（带图片时用 content 数组：文字 + image_url）
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        if (isBlank(imageDataUrl)) {
            userMessage.put("content", prompt);
        } else {
            JSONArray contentArray = new JSONArray();
            JSONObject textPart = new JSONObject();
            textPart.put("type", "text");
            textPart.put("text", prompt);
            contentArray.add(textPart);
            JSONObject imagePart = new JSONObject();
            imagePart.put("type", "image_url");
            JSONObject imageUrl = new JSONObject();
            imageUrl.put("url", imageDataUrl);
            imagePart.put("image_url", imageUrl);
            contentArray.add(imagePart);
            userMessage.put("content", contentArray);
        }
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

    //根据用户信息组装发送给大模型的提示词（面相分析，图片随消息一起发送）
    private String buildFacePrompt(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append("请对以下用户的头像照片进行面相分析:\n");
        sb.append("姓名: ").append(isBlank(user.getName()) ? "未知" : user.getName()).append("\n");
        sb.append("性别: ").append(isBlank(user.getGender()) ? "未知" : user.getGender()).append("\n");
        sb.append("年龄: ").append(user.getAge() == null ? "未知" : user.getAge() + "岁").append("\n");
        sb.append("请输出面相分析内容。");
        return sb.toString();
    }

    // 根据医生信息组装发送给大模型的提示词（面相分析，图片随消息一起发送）
    private String buildFacePrompt(Doctor doctor) {
        StringBuilder sb = new StringBuilder();
        sb.append("请对以下医生的头像照片进行面相分析:\n");
        sb.append("姓名: ").append(isBlank(doctor.getD_name()) ? "未知" : doctor.getD_name()).append("\n");
        sb.append("性别: ").append(isBlank(doctor.getGender()) ? "未知" : doctor.getGender()).append("\n");
        sb.append("年龄: ").append(doctor.getAge() == null ? "未知" : doctor.getAge() + "岁").append("\n");
        if (!isBlank(doctor.getPro_title())) {
            sb.append("职称: ").append(doctor.getPro_title()).append("\n");
        }
        sb.append("请输出面相分析内容。");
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
