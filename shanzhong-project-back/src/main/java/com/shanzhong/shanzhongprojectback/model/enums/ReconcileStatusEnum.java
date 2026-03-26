package com.shanzhong.shanzhongprojectback.model.enums;

/**
 * 订单网点核对状态枚举 (网点/终端视角)
 */
public enum ReconcileStatusEnum {

    UNCHECKED(0, "未核对"),
    CONFIRMED(1, "已核对无误"),
    DISPUTED(2, "异常/有差异");

    private final Integer code;
    private final String description;

    ReconcileStatusEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据 code 获取枚举 (常用于数据转换)
     */
    public static ReconcileStatusEnum getByCode(Integer code) {
        for (ReconcileStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}