package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class StatementVO implements Serializable {

    /**
     * id
     */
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
     * 网点名称
     */
    private String outletName;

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
     * 状态中文显示
     */
    private String statementStatusText;

    /**
     * 驳回原因
     */
    private String disputeReason;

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