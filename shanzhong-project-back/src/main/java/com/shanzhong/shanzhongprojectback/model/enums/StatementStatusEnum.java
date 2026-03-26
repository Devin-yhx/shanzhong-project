package com.shanzhong.shanzhongprojectback.model.enums;

/**
 * 结算单状态枚举
 */
public enum StatementStatusEnum {

    DRAFT("DRAFT", "待财务确认"),
    PENDING_OUTLET("PENDING_OUTLET", "待网点确认"),
    DISPUTED("DISPUTED", "存在异议"),
    COMPLETED("COMPLETED", "对账完成");

    private final String code;
    private final String description;

    StatementStatusEnum(String code, String description) {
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
     * 根据 code 获取枚举
     */
    public static StatementStatusEnum getByCode(String code) {
        for (StatementStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
