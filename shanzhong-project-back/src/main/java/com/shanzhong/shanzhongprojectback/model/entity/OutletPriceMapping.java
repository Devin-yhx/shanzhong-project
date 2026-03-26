package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 网点与价格模板绑定表
 * @TableName outletPriceMapping
 */
@TableName(value ="outletPriceMapping")
@Data
public class OutletPriceMapping {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联网点id
     */
    private Long outletId;

    /**
     * 关联模板id
     */
    private Long templateId;

    /**
     * 生效月份(如2023-10)
     */
    private String applyMonth;

    /**
     * 编辑时间
     */
    private Date editTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}