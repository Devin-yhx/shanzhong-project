package com.shanzhong.shanzhongprojectback.model.dto.order;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单导入请求
 */
@Data
public class OrderImportRequest implements Serializable {

    /**
     * Excel文件base64编码
     */
    private String fileBase64;

    /**
     * 文件名
     */
    private String fileName;

    private static final long serialVersionUID = 1L;
}