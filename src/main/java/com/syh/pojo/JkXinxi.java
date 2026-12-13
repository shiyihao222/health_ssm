package com.syh.pojo;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 健康信息
 * @TableName jk_xinxi
 */
@Data
public class JkXinxi implements Serializable {
    /**
     * 主键id
     */
    private Integer id;

    /**
     * 创建时间
     */
    private Date addtime;

    /**
     * 用户id
     */
    private Integer uid;

    /**
     * 
     */
    private String height;

    /**
     * 体重
     */
    private String weight;

    /**
     * 血压
     */
    private String bloodPressure;

    /**
     * 心率
     */
    private String heartRate;

    /**
     * 更新时间
     */
    private Date updateTime;

    private User user;

    private static final long serialVersionUID = 1L;
}