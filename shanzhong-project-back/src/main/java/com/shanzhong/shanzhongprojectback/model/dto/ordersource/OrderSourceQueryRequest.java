package com.shanzhong.shanzhongprojectback.model.dto.ordersource;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单来源查询请求
 */
@Data
public class OrderSourceQueryRequest extends PageRequest implements Serializable {

    /**
     * 来源名称
     */
    private String sourceName;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}