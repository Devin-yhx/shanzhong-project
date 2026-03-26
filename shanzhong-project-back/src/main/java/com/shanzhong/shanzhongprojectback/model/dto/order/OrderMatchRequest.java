package com.shanzhong.shanzhongprojectback.model.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 订单匹配请求
 */
@Data
public class OrderMatchRequest implements Serializable {

    /**
     * 订单id列表
     */
    private List<Long> orderIds;

    /**
     * 导入批次号 (按批次匹配时使用)
     */
    private String importBatchNo;

    /**
     * 账期月份 (如2023-10，按月份匹配时使用)
     */
    private String billMonth;

    private static final long serialVersionUID = 1L;
}