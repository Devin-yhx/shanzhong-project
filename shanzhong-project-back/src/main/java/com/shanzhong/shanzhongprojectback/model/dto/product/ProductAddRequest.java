package com.shanzhong.shanzhongprojectback.model.dto.product;

import lombok.Data;

import java.io.Serializable;

@Data
public class ProductAddRequest implements Serializable {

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