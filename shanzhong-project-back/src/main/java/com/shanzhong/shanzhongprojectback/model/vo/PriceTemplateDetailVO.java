package com.shanzhong.shanzhongprojectback.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 价格模板明细VO
 */
@Data
public class PriceTemplateDetailVO implements Serializable {

    /**
     * 价格模板明细ID
     */
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 电瓶型号
     */
    private String modelName;

    /**
     * 结算单价
     */
    private BigDecimal settlementPrice;

    private static final long serialVersionUID = 1L;
}