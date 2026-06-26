package com.bank.risk.model;

/**
 * 风控建议枚举
 * <p>
 * AS400风控系统的处理建议
 * </p>
 */
public enum RiskSuggestion {

    /**
     * 通过
     */
    PASS("PASS", "通过", "0"),

    /**
     * 拒绝
     */
    REJECT("REJECT", "拒绝交易", "1"),

    /**
     * 人工审核
     */
    REVIEW("REVIEW", "需人工审核", "2");

    private final String as400Value;
    private final String description;
    private final String as400Code;

    RiskSuggestion(String as400Value, String description, String as400Code) {
        this.as400Value = as400Value;
        this.description = description;
        this.as400Code = as400Code;
    }

    public String getAs400Value() {
        return as400Value;
    }

    public String getDescription() {
        return description;
    }

    public String getAs400Code() {
        return as400Code;
    }

    /**
     * 根据AS400返回值获取枚举
     *
     * @param as400Value AS400返回值 (如 PASS/REJECT/REVIEW)
     * @return 对应的风控建议枚举
     */
    public static RiskSuggestion fromAs400Value(String as400Value) {
        for (RiskSuggestion suggestion : values()) {
            if (suggestion.as400Value.trim().equals(as400Value.trim())) {
                return suggestion;
            }
        }
        throw new IllegalArgumentException("未知的风控建议: " + as400Value);
    }
}
