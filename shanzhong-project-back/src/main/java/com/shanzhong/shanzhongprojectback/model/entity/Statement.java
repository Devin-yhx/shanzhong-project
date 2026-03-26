package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 结算对账单表
 * @TableName statement
 */
@TableName(value ="statement")
@Data
public class Statement {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 对账单流水号
     */
    private String statementNo;

    /**
     * 归属网点id
     */
    private Long outletId;

    /**
     * 账期月份(如2023-10)
     */
    private String billMonth;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态: DRAFT/PENDING_OUTLET/DISPUTED/COMPLETED
     */
    private String statementStatus;

    /**
     * 驳回原因
     */
    private String disputeReason;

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
     * 是否删除(逻辑删除)
     */
    @TableLogic(value = "0", delval = "1")
    private Integer isDelete;
}