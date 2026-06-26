package com.bank.risk.model;

/**
 * 交易渠道枚举
 * <p>
 * AS400风控接口的交易渠道代码
 * </p>
 */
public enum TransChannel {

    /**
     * 柜台
     */
    COUNTER("01", "柜台"),

    /**
     * 网上银行
     */
    ONLINE_BANK("02", "网上银行"),

    /**
     * 手机银行
     */
    MOBILE_BANK("03", "手机银行"),

    /**
     * 自助设备
     */
    ATM("04", "自助设备"),

    /**
     * 电话银行
     */
    PHONE_BANK("05", "电话银行"),

    /**
     * 第三方支付
     */
    THIRD_PARTY("06", "第三方支付");

    private final String code;
    private final String description;

    TransChannel(String code, String description) {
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
     * @return 对应的交易渠道枚举
     */
    public static TransChannel fromCode(String code) {
        for (TransChannel channel : values()) {
            if (channel.code.equals(code.trim())) {
                return channel;
            }
        }
        throw new IllegalArgumentException("未知的交易渠道代码: " + code);
    }
}
