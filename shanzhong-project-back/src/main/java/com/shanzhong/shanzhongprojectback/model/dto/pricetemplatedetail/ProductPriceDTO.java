package com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品价格DTO
 */
@Data
public class ProductPriceDTO implements Serializable {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 结算单价
     */
    private BigDecimal settlementPrice;

    private static final long serialVersionUID = 1L;
}