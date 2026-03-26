package com.shanzhong.shanzhongprojectback.model.dto.ordersource;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单来源添加请求
 */
@Data
public class OrderSourceAddRequest implements Serializable {

    /**
     * 来源名称 (如: 微信小程序, 抖音直播间)
     */
    private String sourceName;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}