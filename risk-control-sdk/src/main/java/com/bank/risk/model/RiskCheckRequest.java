package com.bank.risk.model;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 风控校验请求
 * <p>
 * 新Java系统传递给风控适配器的请求对象
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskCheckRequest {

    /**
     * 交易流水号
     * 外部系统生成，必须唯一
     */
    @NotBlank(message = "交易流水号不能为空")
    @Size(max = 10, message = "交易流水号最大10位")
    private String transNo;

    /**
     * 账号
     */
    @NotBlank(message = "账号不能为空")
    @Size(max = 10, message = "账号最大10位")
    private String accountNo;

    /**
     * 交易金额(元)
     */
    @NotNull(message = "交易金额不能为空")
    @DecimalMin(value = "0.01", message = "交易金额必须大于0")
    private BigDecimal amount;

    /**
     * 交易类型
     */
    @NotNull(message = "交易类型不能为空")
    private TransType transType;

    /**
     * 对方账号(转账时必填)
     */
    private String counterPartyAccountNo;

    /**
     * 客户姓名
     */
    @NotBlank(message = "客户姓名不能为空")
    @Size(max = 20, message = "客户姓名最大20位")
    private String customerName;

    /**
     * 交易渠道
     */
    @NotNull(message = "交易渠道不能为空")
    private TransChannel channel;

    /**
     * 客户ID(可选)
     */
    private String customerId;

    /**
     * IP地址(可选)
     */
    private String ipAddress;

    /**
     * 设备ID(可选)
     */
    private String deviceId;

    /**
     * 交易时间戳
     */
    private Long transTimestamp;
}
