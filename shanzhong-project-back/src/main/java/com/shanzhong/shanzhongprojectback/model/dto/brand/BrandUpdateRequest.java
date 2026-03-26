package com.shanzhong.shanzhongprojectback.model.dto.brand;

import lombok.Data;

import java.io.Serializable;

@Data
public class BrandUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}