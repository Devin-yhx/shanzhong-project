package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单视图对象
 */
@Data
public class OrderVO implements Serializable {

    /**
     * 主键id
     */
    private Long id;

    /**
     * 订单流水号 (上游系统的唯一单号)
     */
    private String orderNo;

    /**
     * 导入批次号 (空表示手动新增，用于批量撤回)
     */
    private String importBatchNo;

    /**
     * 核对月份 (如 2023-10)
     */
    private String applyMonth;

    /**
     * 所属网点id
     */
    private Long outletId;

    /**
     * 网点名称 (导入时的名称快照)
     */
    private String outletName;

    /**
     * 订单来源id (关联 orderSource.id)
     */
    private Long sourceId;

    /**
     * 订单来源名称 (导入时的名称快照)
     */
    private String sourceName;

    /**
     * 商品 id (关联 product.id)
     */
    private Long productId;

    /**
     * 商品型号 (导入时的型号快照)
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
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
     * 订单总金额 (系统应收金额)
     */
    private BigDecimal totalAmount;

    /**
     * 计价匹配状态: UNMATCHED(未匹配)/MATCHED(已匹配)/LOCKED(已锁定)
     */
    private String matchStatus;

    /**
     * 计价匹配状态中文显示
     */
    private String matchStatusText;

    /**
     * 计价匹配失败原因备注
     */
    private String matchRemark;

    /**
     * 核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异
     */
    private Integer reconcileStatus;

    /**
     * 核对状态中文显示
     */
    private String reconcileStatusText;

    /**
     * 财务人员ID
     */
    private Long financeId;

    /**
     * 财务人员姓名
     */
    private String financeName;

    /**
     * 创建者/导入者用户id
     */
    private Long creatorId;

    /**
     * 创建者姓名
     */
    private String creatorName;

    /**
     * 最后修改/核对操作的用户id
     */
    private Long editorId;

    /**
     * 最后修改/核对操作的用户姓名
     */
    private String editorName;

    /**
     * 编辑时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date editTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}