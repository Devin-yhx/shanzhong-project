package com.shanzhong.shanzhongprojectback.model.dto.product;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProductQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 关联品牌id
     */
    private Long brandId;

    /**
     * 品牌名称(冗余)
     */
    private String brandName;

    /**
     * 电瓶型号
     */
    private String modelName;

    /**
     * 状态：1-上架，0-下架
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}