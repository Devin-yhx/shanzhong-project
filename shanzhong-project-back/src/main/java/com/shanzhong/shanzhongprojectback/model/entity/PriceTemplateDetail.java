package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 价格模板明细表
 * @TableName priceTemplateDetail
 */
@TableName(value ="priceTemplateDetail")
@Data
public class PriceTemplateDetail {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联模板id
     */
    private Long templateId;

    /**
     * 关联商品id
     */
    private Long productId;

    /**
     * 结算单价
     */
    private BigDecimal settlementPrice;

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