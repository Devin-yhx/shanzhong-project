package com.shanzhong.shanzhongprojectback.model.dto.outletmapping;

import com.shanzhong.shanzhongprojectback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 网点绑价查询请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OutletMappingQueryRequest extends PageRequest implements Serializable {

    /**
     * 网点名称（模糊查询）
     */
    private String outletName;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 模板名称（模糊查询）
     */
    private String templateName;

    /**
     * 绑定状态：0-未绑定，1-已绑定
     */
    private Integer bindStatus;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    private static final long serialVersionUID = 1L;
}