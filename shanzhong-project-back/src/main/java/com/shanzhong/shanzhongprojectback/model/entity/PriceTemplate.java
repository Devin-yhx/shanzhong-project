package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 价格模板表
 * @TableName priceTemplate
 */
@TableName(value ="priceTemplate")
@Data
public class PriceTemplate {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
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