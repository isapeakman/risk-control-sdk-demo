package com.bank.risk.model;

/**
 * 风险等级枚举
 * <p>
 * 根据风控评分划分的风险等级
 * </p>
 */
public enum RiskLevel {

    /**
     * 低风险 (评分 0-30)
     */
    LOW(0, 30, "低风险"),

    /**
     * 中风险 (评分 31-60)
     */
    MEDIUM(31, 60, "中风险"),

    /**
     * 高风险 (评分 61-80)
     */
    HIGH(61, 80, "高风险"),

    /**
     * 极高风险 (评分 81-100)
     */
    EXTREME(81, 100, "极高风险");

    private final int minScore;
    private final int maxScore;
    private final String description;

    RiskLevel(int minScore, int maxScore, String description) {
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.description = description;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据评分获取风险等级
     *
     * @param score 风控评分
     * @return 对应的风险等级
     */
    public static RiskLevel fromScore(int score) {
        for (RiskLevel level : values()) {
            if (score >= level.minScore && score <= level.maxScore) {
                return level;
            }
        }
        return EXTREME;
    }
}
