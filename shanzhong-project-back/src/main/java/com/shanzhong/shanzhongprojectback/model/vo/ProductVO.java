package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ProductVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 关联品牌id
     */
    private Long brandId;

    /**
     * 品牌名称(冗余)
     */
    private String brandName;

    /**
     * 电瓶型号
     */
    private String modelName;

    /**
     * 状态：1-上架，0-下架
     */
    private Integer status;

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