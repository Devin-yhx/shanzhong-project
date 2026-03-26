package com.shanzhong.shanzhongprojectback.model.dto.order;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 订单查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderQueryRequest extends PageRequest implements Serializable {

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
     * 订单来源id
     */
    private Long sourceId;

    /**
     * 商品 id
     */
    private Long productId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 安装时间范围 - 开始
     */
    private Date installTimeStart;

    /**
     * 安装时间范围 - 结束
     */
    private Date installTimeEnd;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 商品型号
     */
    private String modelName;

    /**
     * 计价匹配状态
     */
    private String matchStatus;

    /**
     * 核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异
     */
    private Integer reconcileStatus;

    /**
     * 财务人员ID
     */
    private Long financeId;

    /**
     * 创建者id
     */
    private Long creatorId;

    /**
     * 创建时间范围 - 开始
     */
    private Date createTimeStart;

    /**
     * 创建时间范围 - 结束
     */
    private Date createTimeEnd;

    /**
     * 最后修改/核对操作的用户id
     */
    private Long editorId;

    private static final long serialVersionUID = 1L;
}