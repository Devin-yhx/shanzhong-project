package com.shanzhong.shanzhongprojectback.model.dto.outlet;

import lombok.Data;

import java.io.Serializable;

@Data
public class OutletStatusUpdateRequest implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 状态：1-正常，0-终止合作
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}