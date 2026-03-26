package com.shanzhong.shanzhongprojectback.model.dto.pricetemplate;

import lombok.Data;

import java.io.Serializable;

@Data
public class PriceTemplateUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    private static final long serialVersionUID = 1L;
}