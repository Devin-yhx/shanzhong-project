package com.shanzhong.shanzhongprojectback.model.dto.order;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单导入错误信息
 */
@Data
public class OrderImportErrorDTO implements Serializable {

    /**
     * 行号
     */
    private Integer rowNumber;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 网点名称
     */
    private String outletName;

    /**
     * 订单来源名称
     */
    private String sourceName;

    /**
     * 订单总金额
     */
    private Double totalAmount;

    /**
     * 核对状态
     */
    private String reconcileStatus;

    /**
     * 订单流水号
     */
    private String orderNo;

    private static final long serialVersionUID = 1L;

    public OrderImportErrorDTO(int rowNum, String errorMessage) {
        this.rowNumber = rowNum;
        this.errorMessage = errorMessage;
    }
}