package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 结算单明细表
 * @TableName statementDetail
 */
@TableName(value ="statementDetail")
@Data
public class StatementDetail {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联结算单id
     */
    private Long statementId;

    /**
     * 关联订单id
     */
    private Long orderId;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 当时匹配的单价快照
     */
    private BigDecimal appliedPrice;

    /**
     * 小计金额
     */
    private BigDecimal subTotal;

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

    /**
     * 是否删除(逻辑删除)
     */
    @TableLogic(value = "0", delval = "1")
    private Integer isDelete;
}