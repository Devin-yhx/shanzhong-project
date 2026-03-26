package com.shanzhong.shanzhongprojectback.model.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 订单导入结果
 */
@Data
public class OrderImportResultDTO implements Serializable {

    /**
     * 导入批次号
     */
    private String importBatchNo;

    /**
     * 成功导入数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failCount;

    /**
     * 错误列表
     */
    private List<OrderImportErrorDTO> errorList;

    private static final long serialVersionUID = 1L;
}