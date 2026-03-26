package com.shanzhong.shanzhongprojectback.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单来源视图对象
 */
@Data
public class OrderSourceVO implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 来源名称 (如: 微信小程序, 抖音直播间)
     */
    private String sourceName;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 编辑时间
     */
    private Date editTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}