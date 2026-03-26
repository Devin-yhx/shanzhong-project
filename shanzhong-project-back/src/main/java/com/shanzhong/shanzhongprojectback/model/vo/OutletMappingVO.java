package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 网点绑价视图对象
 */
@Data
public class OutletMappingVO implements Serializable {

    /**
     * 网点ID
     */
    private Long outletId;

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
     * 网点状态：1-正常，0-终止合作
     */
    private Integer outletStatus;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 模板备注
     */
    private String templateRemark;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    /**
     * 绑定ID（outletPriceMapping表的主键）
     */
    private Long mappingId;

    /**
     * 绑定时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date bindTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}