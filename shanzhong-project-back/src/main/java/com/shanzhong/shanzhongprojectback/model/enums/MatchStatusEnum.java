package com.shanzhong.shanzhongprojectback.model.enums;

/**
 * 订单计价匹配状态枚举 (系统/财务视角)
 */
public enum MatchStatusEnum {

    UNMATCHED("UNMATCHED", "未匹配"),
    MATCHED("MATCHED", "已匹配"),
    LOCKED("LOCKED", "已锁定");

    private final String code;
    private final String description;

    MatchStatusEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据 code 获取枚举 (常用于数据转换)
     */
    public static MatchStatusEnum getByCode(String code) {
        for (MatchStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}