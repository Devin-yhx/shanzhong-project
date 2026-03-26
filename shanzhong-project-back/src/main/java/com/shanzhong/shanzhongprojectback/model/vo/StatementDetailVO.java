package com.shanzhong.shanzhongprojectback.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class StatementDetailVO implements Serializable {

    /**
     * id
     */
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
     * 品牌名称
     */
    private String brandName;

    /**
     * 型号名称
     */
    private String modelName;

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