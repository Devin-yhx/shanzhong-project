package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class PriceTemplateVO implements Serializable {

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

    /**
     * 该模板下已配置的商品数量
     */
    private Integer productCount;

    /**
     * 已绑定的网点数量
     */
    private Integer outletCount;

    /**
     * 编辑时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date editTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    private static final long serialVersionUID = 1L;
}