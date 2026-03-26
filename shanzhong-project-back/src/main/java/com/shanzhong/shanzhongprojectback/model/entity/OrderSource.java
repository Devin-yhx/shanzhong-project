package com.shanzhong.shanzhongprojectback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 订单来源表
 * @TableName orderSource
 */
@TableName(value = "orderSource")
@Data
public class OrderSource {
    /**
     * 主键id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 来源名称 (如: 微信小程序, 抖音直播间)
     */
    private String sourceName;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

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

    private static final long serialVersionUID = 1L;
}