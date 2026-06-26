package com.bank.risk.adapter;

import com.bank.risk.model.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 适配器演示程序
 * <p>
 * 演示AS400风控适配器的各种使用场景
 * </p>
 */
@Component
public class RiskAdapterDemo implements CommandLineRunner {

    private final As400RiskControlAdapter adapter;

    public RiskAdapterDemo(As400RiskControlAdapter adapter) {
        this.adapter = adapter;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         AS400风控系统适配器 - 演示程序                      ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();

        // 场景1: 正常存款 - 应该通过
        demoNormalDeposit();

        // 场景2: 大额存款 - 应该审核
        demoLargeAmountDeposit();

        // 场景3: 可疑账户 - 应该拒绝
        demoSuspiciousAccount();

        // 场景4: 转账交易
        demoTransfer();

        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("演示完成!");
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }

    /**
     * 场景1: 正常存款 - 应该通过
     */
    private void demoNormalDeposit() {
        System.out.println("───────────────────────────────────────────────────────────");
        System.out.println("场景1: 正常存款");
        System.out.println("───────────────────────────────────────────────────────────");

        RiskCheckRequest request = RiskCheckRequest.builder()
                .transNo("TXN00001")
                .accountNo("6222021234567890")
                .amount(new BigDecimal("1000.00"))
                .transType(TransType.DEPOSIT)
                .customerName("张三")
                .channel(TransChannel.COUNTER)
                .build();

        executeAndPrint(request);
    }

    /**
     * 场景2: 大额存款 - 应该审核
     */
    private void demoLargeAmountDeposit() {
        System.out.println("\n───────────────────────────────────────────────────────────");
        System.out.println("场景2: 大额存款(60万) - 预期触发审核");
        System.out.println("───────────────────────────────────────────────────────────");

        RiskCheckRequest request = RiskCheckRequest.builder()
                .transNo("TXN00002")
                .accountNo("6222021234567890")
                .amount(new BigDecimal("600000.00"))
                .transType(TransType.DEPOSIT)
                .customerName("李四")
                .channel(TransChannel.ONLINE_BANK)
                .build();

        executeAndPrint(request);
    }

    /**
     * 场景3: 可疑账户 - 应该拒绝
     */
    private void demoSuspiciousAccount() {
        System.out.println("\n───────────────────────────────────────────────────────────");
        System.out.println("场景3: 可疑账户(以89开头的账号) - 预期被拒绝");
        System.out.println("───────────────────────────────────────────────────────────");

        RiskCheckRequest request = RiskCheckRequest.builder()
                .transNo("TXN00003")
                .accountNo("8965432100")
                .amount(new BigDecimal("5000.00"))
                .transType(TransType.WITHDRAW)
                .customerName("王五")
                .channel(TransChannel.ATM)
                .build();

        executeAndPrint(request);
    }

    /**
     * 场景4: 转账交易
     */
    private void demoTransfer() {
        System.out.println("\n───────────────────────────────────────────────────────────");
        System.out.println("场景4: 正常转账");
        System.out.println("───────────────────────────────────────────────────────────");

        RiskCheckRequest request = RiskCheckRequest.builder()
                .transNo("TXN00004")
                .accountNo("6222021234567890")
                .amount(new BigDecimal("50000.00"))
                .transType(TransType.TRANSFER)
                .counterPartyAccountNo("6222029876543210")
                .customerName("赵六")
                .channel(TransChannel.MOBILE_BANK)
                .build();

        executeAndPrint(request);
    }

    private void executeAndPrint(RiskCheckRequest request) {
        try {
            RiskCheckResult result = adapter.checkRisk(request);

            System.out.println("交易流水号: " + result.getTransNo());
            System.out.println("返回码: " + result.getReturnCode());
            System.out.println("是否通过: " + (result.isPassed() ? "✓ 通过" : "✗ 不通过"));
            System.out.println("风控评分: " + result.getRiskScore() + " (" + result.getRiskLevel().getDescription() + ")");
            System.out.println("建议: " + result.getSuggestion().getDescription());

            if (result.getHitRules().length > 0) {
                System.out.println("命中规则: " + String.join(", ", result.getHitRules()));
                System.out.println("规则描述: " + result.getRuleDescription());
            }

            System.out.println("AS400原始返回: " + result.getAs400ReturnCode() + " - " + result.getAs400ReturnMessage());
            System.out.println("响应耗时: " + result.getResponseTime() + "ms");

        } catch (Exception e) {
            System.out.println("调用失败: " + e.getMessage());
        }
    }
}
