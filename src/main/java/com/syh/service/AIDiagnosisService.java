package com.syh.service;

import com.syh.pojo.Doctor;
import com.syh.pojo.EatRecord;
import com.syh.pojo.JkPinggu;
import com.syh.pojo.JkXinxi;
import com.syh.pojo.Message;
import com.syh.pojo.SportRecord;
import com.syh.pojo.User;

import java.util.List;
import java.util.Map;

/**
 * AI 健康诊断业务接口
 * 负责调用大模型接口，根据用户的健康信息生成健康评估与建议，
 * 以及根据用户头像生成 AI 面相分析
 */
public interface AIDiagnosisService {

    /**
     * 调用大模型对一条健康信息进行诊断
     *
     * @param jk 健康信息（包含所属用户、身高、体重、血压、心率等）
     * @return 诊断结果，包含 success（是否成功）、mode（诊断模式）、
     *         content（AI 诊断内容）、message（提示或错误信息）
     */
    Map<String, Object> diagnosis(JkXinxi jk);

    /**
     * 计算 BMI 健康指数，并附带健康范围说明
     *
     * @param jk 健康信息
     * @return 例如 "22.86(正常)"，数据不合法时返回空字符串
     */
    String jiSuanBMI(JkXinxi jk);

    /**
     * 根据用户头像调用多模态大模型进行面相分析。
     *
     * @param user         用户（提供姓名、性别、年龄作为提示信息）
     * @param photoDataUrl 头像图片的 data URL（data:image/jpeg;base64,...），为空表示没有可用头像
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（面相分析内容）、message（提示或错误信息）
     */
    Map<String, Object> faceAnalysis(User user, String photoDataUrl);

    /**
     * 根据医生头像调用多模态大模型进行面相分析。
     *
     * @param doctor       医生（提供姓名、性别、年龄、职称作为提示信息）
     * @param photoDataUrl 头像图片的 data URL（data:image/jpeg;base64,...），为空表示没有可用头像
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（面相分析内容）、message（提示或错误信息）
     */
    Map<String, Object> faceAnalysis(Doctor doctor, String photoDataUrl);

    /**
     * 根据用户的健康信息、饮食记录和运动记录，调用大模型综合评估患者当前状态。
     *
     * @param user       用户（提供姓名、性别、年龄等基本信息）
     * @param healthList 该用户的健康信息（按时间倒序，可为空）
     * @param eatList    该用户的饮食记录（按时间倒序，可为空）
     * @param sportList  该用户的运动记录（按时间倒序，可为空）
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（患者状态分析内容）、message（提示或错误信息）
     */
    Map<String, Object> patientAnalysis(User user, List<JkXinxi> healthList,
                                        List<EatRecord> eatList, List<SportRecord> sportList);

    /**
     * 根据医生做出的健康评估记录和回复过的问答记录，
     * 调用大模型分析该医生的工作情况（评估质量、回复质量、不足与建议）。
     *
     * @param doctor      医生（提供姓名、性别、年龄、职称等基本信息）
     * @param pingguList  该医生做出的健康评估（按记录时间倒序，可为空）
     * @param messageList 该医生回复过的问答记录（按回复时间倒序，可为空）
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（医生工作分析内容）、message（提示或错误信息）
     */
    Map<String, Object> doctorWorkAnalysis(Doctor doctor, List<JkPinggu> pingguList,
                                           List<Message> messageList);

    /**
     * 根据单条饮食记录（早餐、午餐、晚餐）并结合该用户近期的其他饮食记录，
     * 调用大模型分析该条饮食记录的膳食结构合理性与健康影响。
     *
     * @param record       当前饮食记录（包含早餐、午餐、晚餐、创建时间）
     * @param user         该饮食记录所属用户（提供姓名、性别、年龄等基本信息，可为空）
     * @param userEatList  该用户的全部饮食记录（按时间倒序，可为空；其中会排除当前记录）
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（饮食分析内容）、message（提示或错误信息）
     */
    Map<String, Object> eatAnalysis(EatRecord record, User user, List<EatRecord> userEatList);

    /**
     * 根据单条运动记录（锻炼项目、锻炼时长、锻炼内容）并结合该用户近期的其他运动记录，
     * 调用大模型分析该条运动记录的运动量合理性与健康影响。
     *
     * @param record        当前运动记录（包含锻炼项目、时长、内容、创建时间）
     * @param user          该运动记录所属用户（提供姓名、性别、年龄等基本信息，可为空）
     * @param userSportList 该用户的全部运动记录（按时间倒序，可为空；其中会排除当前记录）
     * @return 分析结果，包含 success（是否成功）、mode（分析模式）、
     *         content（运动分析内容）、message（提示或错误信息）
     */
    Map<String, Object> sportAnalysis(SportRecord record, User user, List<SportRecord> userSportList);
}
