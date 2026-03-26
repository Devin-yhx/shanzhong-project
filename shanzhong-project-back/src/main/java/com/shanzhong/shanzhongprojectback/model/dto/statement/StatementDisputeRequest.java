package com.shanzhong.shanzhongprojectback.model.dto.statement;

import lombok.Data;

import java.io.Serializable;

@Data
public class StatementDisputeRequest implements Serializable {

    /**
     * 结算单id
     */
    private Long statementId;

    /**
     * 驳回原因
     */
    private String disputeReason;

    private static final long serialVersionUID = 1L;
}