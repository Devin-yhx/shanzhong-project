package com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail;

import lombok.Data;

import java.io.Serializable;

/**
 * 移除价格模板明细请求
 */
@Data
public class PriceTemplateDetailRemoveRequest implements Serializable {

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 商品ID
     */
    private Long productId;

    private static final long serialVersionUID = 1L;
}