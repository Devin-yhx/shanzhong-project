package com.shanzhong.shanzhongprojectback.model.dto.outletmapping;

import lombok.Data;

import java.io.Serializable;

/**
 * 网点绑定模板请求
 */
@Data
public class OutletMappingBindRequest implements Serializable {

    /**
     * 网点ID
     */
    private Long outletId;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    private static final long serialVersionUID = 1L;
}