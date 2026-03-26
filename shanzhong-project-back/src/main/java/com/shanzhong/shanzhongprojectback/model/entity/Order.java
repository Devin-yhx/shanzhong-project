package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单表（原 installOrder 表重构）
 * @TableName order
 */
@TableName("installorder")
@Data
public class Order {
    /**
     * 主键id
     */
    @TableId(type = IdType.ASSIGN_ID)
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
     * 计价匹配失败原因备注
     */
    private String matchRemark;

    /**
     * 核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异
     */
    private Integer reconcileStatus;

    /**
     * 当前负责处理的财务人员ID
     */
    private Long financeId;

    /**
     * 创建者/导入者用户id
     */
    private Long creatorId;

    /**
     * 最后修改/核对操作的用户id
     */
    private Long editorId;

    /**
     * 是否删除(逻辑删除)
     */
    @TableLogic(value = "0", delval = "1")
    private Integer isDelete;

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

    /**
     * 当时匹配的单价快照 (非数据库字段)
     */
    @TableField(exist = false)
    private BigDecimal tempAppliedPrice;
}
