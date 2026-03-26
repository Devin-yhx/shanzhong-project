package com.shanzhong.shanzhongprojectback.model.dto.brand;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
public class BrandQueryRequest extends PageRequest implements Serializable {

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