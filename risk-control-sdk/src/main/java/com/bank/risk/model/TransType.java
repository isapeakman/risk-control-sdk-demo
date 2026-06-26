package com.bank.risk.model;

/**
 * 交易类型枚举
 * <p>
 * 对应AS400风控接口的交易类型代码
 * </p>
 */
public enum TransType {

    /**
     * 存款
     */
    DEPOSIT("001", "存款"),

    /**
     * 取款
     */
    WITHDRAW("002", "取款"),

    /**
     * 转账
     */
    TRANSFER("003", "转账"),

    /**
     * 购买理财
     */
    PURCHASE_FINANCIAL("004", "购买理财"),

    /**
     * 赎回理财
     */
    REDEEM_FINANCIAL("005", "赎回理财"),

    /**
     * 还款
     */
    REPAYMENT("006", "还款");

    private final String code;
    private final String description;

    TransType(String code, String description) {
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
     * 根据AS400代码获取枚举
     *
     * @param code AS400代码
     * @return 对应的交易类型枚举
     */
    public static TransType fromCode(String code) {
        for (TransType type : values()) {
            if (type.code.equals(code.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的交易类型代码: " + code);
    }
}
