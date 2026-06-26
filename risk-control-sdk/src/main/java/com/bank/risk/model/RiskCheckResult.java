package com.bank.risk.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 风控校验结果
 * <p>
 * 新Java系统期望的风控结果格式
 * </p>
 */
@Data
@Builder
public class RiskCheckResult {

    /**
     * 返回码
     * 000 = 通过
     * 001 = 拒绝
     * 002 = 人工审核
     */
    private String returnCode;

    /**
     * 是否通过
     */
    private boolean passed;

    /**
     * 风控评分 (0-99999)
     */
    private int riskScore;

    /**
     * 风险等级
     */
    private RiskLevel riskLevel;

    /**
     * 风控建议
     */
    private RiskSuggestion suggestion;

    /**
     * 命中的风控规则列表
     */
    private String[] hitRules;

    /**
     * 规则描述
     */
    private String ruleDescription;

    /**
     * AS400原始返回码
     */
    private String as400ReturnCode;

    /**
     * AS400原始返回信息
     */
    private String as400ReturnMessage;

    /**
     * 交易流水号
     */
    private String transNo;

    /**
     * 风控系统响应时间(毫秒)
     */
    private long responseTime;

    /**
     * 创建通过结果
     */
    public static RiskCheckResult pass(String transNo, int riskScore, String... hitRules) {
        return RiskCheckResult.builder()
                .transNo(transNo)
                .returnCode("000")
                .passed(true)
                .riskScore(riskScore)
                .riskLevel(RiskLevel.fromScore(riskScore))
                .suggestion(RiskSuggestion.PASS)
                .hitRules(hitRules)
                .build();
    }

    /**
     * 创建拒绝结果
     */
    public static RiskCheckResult reject(String transNo, int riskScore, String ruleDescription, String... hitRules) {
        return RiskCheckResult.builder()
                .transNo(transNo)
                .returnCode("001")
                .passed(false)
                .riskScore(riskScore)
                .riskLevel(RiskLevel.fromScore(riskScore))
                .suggestion(RiskSuggestion.REJECT)
                .ruleDescription(ruleDescription)
                .hitRules(hitRules)
                .build();
    }

    /**
     * 创建需审核结果
     */
    public static RiskCheckResult review(String transNo, int riskScore, String ruleDescription, String... hitRules) {
        return RiskCheckResult.builder()
                .transNo(transNo)
                .returnCode("002")
                .passed(false)
                .riskScore(riskScore)
                .riskLevel(RiskLevel.fromScore(riskScore))
                .suggestion(RiskSuggestion.REVIEW)
                .ruleDescription(ruleDescription)
                .hitRules(hitRules)
                .build();
    }
}
