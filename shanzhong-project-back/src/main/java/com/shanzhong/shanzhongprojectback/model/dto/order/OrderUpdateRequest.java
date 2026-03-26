package com.shanzhong.shanzhongprojectback.model.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单更新请求
 */
@Data
public class OrderUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 订单流水号
     */
    private String orderNo;

    /**
     * 导入批次号
     */
    private String importBatchNo;

    /**
     * 核对月份
     */
    private String applyMonth;

    /**
     * 所属网点id
     */
    private Long outletId;

    /**
     * 网点名称
     */
    private String outletName;

    /**
     * 订单来源id
     */
    private Long sourceId;

    /**
     * 订单来源名称
     */
    private String sourceName;

    /**
     * 商品 id
     */
    private Long productId;

    /**
     * 商品型号
     */
    private String modelName;

    /**
     * 安装数量
     */
    private Integer quantity;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 安装时间
     */
    private Date installTime;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 联系地址
     */
    private String contactAddress;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 计价匹配状态
     */
    private String matchStatus;

    /**
     * 计价匹配失败原因备注
     */
    private String matchRemark;

    /**
     * 核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异
     */
    private Integer reconcileStatus;

    /**
     * 财务人员ID
     */
    private Long financeId;

    /**
     * 最后修改/核对操作的用户id
     */
    private Long editorId;

    private static final long serialVersionUID = 1L;
}