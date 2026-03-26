package com.shanzhong.shanzhongprojectback.model.dto.product;

import lombok.Data;

import java.io.Serializable;

@Data
public class ProductUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 关联品牌id
     */
    private Long brandId;

    /**
     * 电瓶型号
     */
    private String modelName;

    private static final long serialVersionUID = 1L;
}