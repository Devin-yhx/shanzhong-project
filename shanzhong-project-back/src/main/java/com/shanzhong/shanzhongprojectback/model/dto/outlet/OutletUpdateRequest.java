package com.shanzhong.shanzhongprojectback.model.dto.outlet;

import lombok.Data;

import java.io.Serializable;

@Data
public class OutletUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 网点名称
     */
    private String outletName;

    /**
     * 所在城市
     */
    private String city;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 状态：1-正常，0-终止合作
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}