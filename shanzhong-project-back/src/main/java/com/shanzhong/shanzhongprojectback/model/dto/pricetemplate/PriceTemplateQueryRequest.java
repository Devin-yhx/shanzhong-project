package com.shanzhong.shanzhongprojectback.model.dto.pricetemplate;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class PriceTemplateQueryRequest extends PageRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    private static final long serialVersionUID = 1L;
}