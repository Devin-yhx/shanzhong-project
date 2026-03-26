package com.shanzhong.shanzhongprojectback.model.dto.order;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 订单 Excel 导入数据映射
 */
@Data
public class OrderExcelDTO {

    /**
     * 订单流水号
     */
    @ExcelProperty("订单号")
    private String orderNo;

    /**
     * 导入批次号
     */
    @ExcelProperty("导入批次号")
    private String importBatchNo;

    /**
     * 核对月份
     */
    @ExcelProperty("核对月份")
    private String applyMonth;

    /**
     * 网点名称
     */
    @ExcelProperty("网点名称")
    private String outletName;

    /**
     * 订单来源名称 (如: 微信小程序, 抖音直播间)
     */
    @ExcelProperty("订单来源")
    private String sourceName;

    /**
     * 商品型号
     */
    @ExcelProperty("商品型号")
    private String modelName;

    /**
     * 安装数量
     */
    @ExcelProperty("安装数量")
    private Integer quantity;

    /**
     * 品牌名称
     */
    @ExcelProperty("品牌名称")
    private String brandName;

    /**
     * 安装时间
     */
    @ExcelProperty("安装时间")
    private Date installTime;

    /**
     * 联系人
     */
    @ExcelProperty("联系人")
    private String contactPerson;

    /**
     * 联系电话
     */
    @ExcelProperty("联系电话")
    private String contactPhone;

    /**
     * 联系地址
     */
    @ExcelProperty("联系地址")
    private String contactAddress;

    /**
     * 订单总金额
     */
    @ExcelProperty("订单金额")
    private Double totalAmount;

    /**
     * 核对状态: 0-未核对, 1-已核对无误, 2-异常/有差异
     */
    @ExcelProperty("核对状态")
    private String reconcileStatus;

    /**
     * 创建时间
     */
    @ExcelProperty("创建时间")
    private Date createTime;

    private static final long serialVersionUID = 1L;
}