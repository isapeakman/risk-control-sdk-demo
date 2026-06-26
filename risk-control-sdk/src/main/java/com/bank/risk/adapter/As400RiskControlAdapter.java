package com.bank.risk.adapter;

import com.bank.risk.as400.As400RiskRequest;
import com.bank.risk.as400.As400RiskResponse;
import com.bank.risk.as400.As400RiskServiceInterface;
import com.bank.risk.as400.As400Utils;
import com.bank.risk.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * AS400风控系统适配器
 * <p>
 * 核心功能:
 * <ul>
 *   <li>将Java系统的请求转换为AS400定长报文格式</li>
 *   <li>调用AS400风控接口</li>
 *   <li>解析AS400定长响应并转换为Java对象</li>
 * </ul>
 * </p>
 * <p>
 * <b>适配器模式应用:</b>
 * <pre>
 * 新Java服务 ──→ 适配器 ──→ AS400风控接口
 *          RiskCheckRequest    As400RiskRequest
 *                                   ↓
 *                           AS400定长报文
 *                                   ↓
 *          RiskCheckResult ←── 适配器 ←── As400RiskResponse
 * </pre>
 * </p>
 *
 * @author bank-risk-sdk
 * @since 1.0.0
 */
@Component
public class As400RiskControlAdapter {

    private static final Logger log = LoggerFactory.getLogger(As400RiskControlAdapter.class);

    /**
     * AS400金额字段长度(分单位)
     * 例如: 1000.50元 = 100050分
     */
    private static final int AMOUNT_SCALE = 2;

    private final As400RiskServiceInterface as400RiskService;

    /**
     * 构造函数注入AS400服务
     *
     * @param as400RiskService AS400风控服务(实际生产中可能是TUXEDO/MQ等)
     */
    public As400RiskControlAdapter(As400RiskServiceInterface as400RiskService) {
        this.as400RiskService = as400RiskService;
    }

    /**
     * 执行风控校验
     * <p>
     * 完整流程:
     * <ol>
     *   <li>参数校验</li>
     *   <li>构建AS400请求报文</li>
     *   <li>调用AS400风控接口</li>
     *   <li>解析AS400响应报文</li>
     *   <li>转换为Java结果对象</li>
     * </ol>
     * </p>
     *
     * @param request Java系统的风控请求
     * @return 风控校验结果
     * @throws IllegalArgumentException 参数校验失败
     * @throws RiskCheckException      风控接口调用失败
     */
    public RiskCheckResult checkRisk(RiskCheckRequest request) {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 参数校验
            validateRequest(request);

            log.info("开始风控校验, 交易流水号: {}, 账号: {}, 金额: {}, 类型: {}",
                    request.getTransNo(),
                    request.getAccountNo(),
                    request.getAmount(),
                    request.getTransType());

            // 2. 构建AS400请求
            As400RiskRequest as400Request = buildAs400Request(request);

            // 3. 调用AS400接口
            String as400ResponseStr = as400RiskService.callRiskCheck(as400Request);

            // 4. 解析AS400响应
            As400RiskResponse as400Response = As400RiskResponse.parse(as400ResponseStr);

            // 5. 转换为Java结果
            RiskCheckResult result = convertToResult(request, as400Response);

            long costTime = System.currentTimeMillis() - startTime;
            result.setResponseTime(costTime);

            log.info("风控校验完成, 交易流水号: {}, 结果: {}, 评分: {}, 耗时: {}ms",
                    request.getTransNo(),
                    result.getSuggestion(),
                    result.getRiskScore(),
                    costTime);

            return result;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("风控接口调用失败, 交易流水号: {}", request.getTransNo(), e);
            throw new RiskCheckException("风控接口调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 批量名单查询
     * <p>
     * 实际生产中可能是批量文件接口或MQ订阅
     * </p>
     *
     * @param transNos 交易流水号列表
     * @return 名单查询结果列表
     */
    public List<NameCheckResult> batchNameCheck(List<String> transNos) {
        // 模拟批量查询
        return transNos.stream()
                .map(transNo -> NameCheckResult.builder()
                        .transNo(transNo)
                        .hitBlackList(false)
                        .riskLevel(RiskLevel.LOW)
                        .build())
                .collect(java.util.stream.Collectors.toList());
    }

    // ==================== 私有方法 ====================

    /**
     * 参数校验
     */
    private void validateRequest(RiskCheckRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("风控请求不能为空");
        }
        if (request.getTransNo() == null || request.getTransNo().trim().isEmpty()) {
            throw new IllegalArgumentException("交易流水号不能为空");
        }
        if (request.getTransNo().length() > 10) {
            throw new IllegalArgumentException("交易流水号最大10位");
        }
        if (request.getAccountNo() == null || request.getAccountNo().trim().isEmpty()) {
            throw new IllegalArgumentException("账号不能为空");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("交易金额必须大于0");
        }
    }

    /**
     * 构建AS400请求报文
     */
    As400RiskRequest buildAs400Request(RiskCheckRequest request) {
        As400RiskRequest as400Request = new As400RiskRequest();

        as400Request.setTransNo(request.getTransNo());
        as400Request.setAccountNo(request.getAccountNo());

        // 金额转换为分
        as400Request.setAmountInCents(convertToCents(request.getAmount()));

        // 交易时间
        as400Request.setTransTime(As400Utils.getCurrentTransTime());

        // 交易类型
        as400Request.setTransType(request.getTransType().getCode());

        // 对方账号
        as400Request.setCounterPartyAccountNo(request.getCounterPartyAccountNo());

        // 客户姓名
        as400Request.setCustomerName(request.getCustomerName());

        // 交易渠道
        as400Request.setChannel(request.getChannel().getCode());

        return as400Request;
    }

    /**
     * 将Java金额转换为AS400分单位金额
     * <p>
     * 例如: 1000.50元 -> 100050分
     */
    long convertToCents(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.movePointRight(AMOUNT_SCALE).longValue();
    }

    /**
     * 转换金额字符串(分)为Java金额
     */
    BigDecimal convertFromCents(String amountStr) {
        if (amountStr == null || amountStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        long cents = Long.parseLong(amountStr.trim());
        return BigDecimal.valueOf(cents).movePointLeft(AMOUNT_SCALE);
    }

    /**
     * 解析AS400响应并转换为Java结果对象
     */
    RiskCheckResult convertToResult(RiskCheckRequest request, As400RiskResponse as400Response) {
        As400RiskResponse.ReturnCode returnCode = as400Response.getReturnCodeEnum();
        int riskScore = as400Response.getRiskScoreValue();
        // AS400评分范围是0-99999，归一化到0-100
        int normalizedScore = Math.min(riskScore / 1000, 100);
        RiskLevel riskLevel = RiskLevel.fromScore(normalizedScore);
        RiskSuggestion suggestion = RiskSuggestion.fromAs400Value(as400Response.getSuggestion());

        // 解析命中的规则
        String[] hitRules = parseHitRules(as400Response.getHitRules());

        // 根据返回码构建结果
        RiskCheckResult.RiskCheckResultBuilder builder = RiskCheckResult.builder()
                .transNo(request.getTransNo())
                .riskScore(riskScore)
                .riskLevel(riskLevel)
                .suggestion(suggestion)
                .hitRules(hitRules)
                .as400ReturnCode(as400Response.getReturnCode())
                .as400ReturnMessage(as400Response.getSuggestion());

        switch (returnCode) {
            case PASS:
                return builder
                        .returnCode("000")
                        .passed(true)
                        .build();
            case REJECT:
                return builder
                        .returnCode("001")
                        .passed(false)
                        .ruleDescription(buildRuleDescription(hitRules))
                        .build();
            case REVIEW:
                return builder
                        .returnCode("002")
                        .passed(false)
                        .ruleDescription(buildRuleDescription(hitRules))
                        .build();
            default:
                throw new IllegalStateException("未知的返回码: " + returnCode);
        }
    }

    /**
     * 解析命中的规则列表
     */
    String[] parseHitRules(String hitRulesStr) {
        if (hitRulesStr == null || hitRulesStr.trim().isEmpty()) {
            return new String[0];
        }
        return Arrays.stream(hitRulesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    /**
     * 构建规则描述
     */
    String buildRuleDescription(String[] hitRules) {
        if (hitRules == null || hitRules.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String rule : hitRules) {
            sb.append(getRuleDescription(rule)).append("; ");
        }
        return sb.toString();
    }

    /**
     * 根据规则编号获取规则描述
     */
    String getRuleDescription(String ruleCode) {
        String trimmedCode = ruleCode.trim();
        switch (trimmedCode) {
            case "R001":
                return "大额交易(超过50万)触发审核";
            case "R002":
                return "短时间多次转账";
            case "R003":
                return "可疑账户";
            case "R004":
                return "新客户大额转入";
            case "R005":
                return "制裁名单命中";
            default:
                return "未知规则: " + ruleCode;
        }
    }

    /**
     * 风控异常
     */
    public static class RiskCheckException extends RuntimeException {
        public RiskCheckException(String message) {
            super(message);
        }

        public RiskCheckException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
