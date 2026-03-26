package com.shanzhong.shanzhongprojectback.model.dto.pricetemplatedetail;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 批量保存价格模板明细请求
 */
@Data
public class PriceTemplateDetailBatchSaveRequest implements Serializable {

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 商品价格列表
     */
    private List<ProductPriceDTO> productPriceList;

    private static final long serialVersionUID = 1L;
}