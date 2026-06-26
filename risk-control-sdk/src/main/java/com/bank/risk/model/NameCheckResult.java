package com.bank.risk.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 批量名单查询结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NameCheckResult {

    /**
     * 交易流水号
     */
    private String transNo;

    /**
     * 是否命中黑名单
     */
    private boolean hitBlackList;

    /**
     * 命中名单类型 (制裁名单/欺诈名单/其他)
     */
    private String listType;

    /**
     * 命中原因
     */
    private String reason;

    /**
     * 风险等级
     */
    private RiskLevel riskLevel;
}
