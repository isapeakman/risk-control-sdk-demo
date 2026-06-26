package com.bank.risk;

import com.bank.risk.adapter.As400RiskControlAdapter;
import com.bank.risk.model.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
@EnableFeignClients
public class RiskControlSdkDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(RiskControlSdkDemoApplication.class, args);
    }

    @Bean
    public CommandLineRunner run(As400RiskControlAdapter adapter) {
        return args -> {
            RiskCheckRequest request = RiskCheckRequest.builder()
                    .transNo("TXN0000001")
                    .accountNo("1234567890")
                    .amount(new BigDecimal("1000.00"))
                    .transType(TransType.TRANSFER)
                    .channel(TransChannel.ONLINE_BANK)
                    .counterPartyAccountNo("0987654321")
                    .customerName("张三")
                    .build();

            RiskCheckResult result = adapter.checkRisk(request);
            System.out.println("风控校验结果: " + result);
        };
    }
}
