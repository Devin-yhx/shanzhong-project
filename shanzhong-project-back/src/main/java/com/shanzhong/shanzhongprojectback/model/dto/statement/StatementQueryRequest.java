package com.shanzhong.shanzhongprojectback.model.dto.statement;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class StatementQueryRequest extends PageRequest implements Serializable {

    /**
     * 账期月份 (如2023-10)
     */
    private String billMonth;

    /**
     * 网点id
     */
    private Long outletId;

    /**
     * 结算单状态: DRAFT/PENDING_OUTLET/DISPUTED/COMPLETED
     */
    private String statementStatus;

    private static final long serialVersionUID = 1L;
}