package com.bank.risk.as400;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;

/**
 * AS400风控服务Feign实现
 * 
 * 该类使用OpenFeign客户端调用AS400风控接口，适用于引入了Spring Cloud OpenFeign的项目。
 * 
 * 实现逻辑：
 * 1. 将As400RiskRequest转换为定长报文字符串
 * 2. 通过Feign客户端发送POST请求到AS400 HTTP网关
 * 3. 接收响应并返回原始字符串
 */
public class As400RiskService implements As400RiskServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(As400RiskService.class);

    private final As400RiskFeignClient as400RiskFeignClient;

    /**
     * 构造函数注入Feign客户端
     *
     * @param as400RiskFeignClient AS400风控Feign客户端
     */
    public As400RiskService(As400RiskFeignClient as400RiskFeignClient) {
        this.as400RiskFeignClient = as400RiskFeignClient;
    }

    /**
     * 调用AS400风控接口进行风险检查
     *
     * @param request AS400风控请求对象，包含风控检查所需的交易信息
     * @return 风控检查结果字符串，通常包含返回码和其他相关信息
     */
    @Override
    public String callRiskCheck(As400RiskRequest request) {
        String requestStr = request.toFixedLengthString();
        log.info("AS400风控接口被调用(Feign), 交易流水号: {}", request.getTransNo());
        log.debug("AS400请求报文: [{}]", requestStr);

        ResponseEntity<String> responseEntity = as400RiskFeignClient.checkRisk(requestStr);
        String response = responseEntity.getBody();

        log.info("AS400风控接口返回, 交易流水号: {}, 返回码: {}",
                request.getTransNo(), response != null && response.length() >= 3 ? response.substring(0, 3) : "UNKNOWN");
        log.debug("AS400响应报文: [{}]", response);

        return response;
    }

    /**
     * 熔断降级方法
     * 
     * 当AS400风控接口调用失败或超时触发熔断时，调用此方法返回降级响应。
     *
     * @param request   原始请求对象
     * @param throwable 异常信息
     * @return 降级响应字符串
     */
    public String fallbackRiskCheck(As400RiskRequest request, Throwable throwable) {
        log.error("AS400风控接口熔断降级触发, 交易流水号: {}, 原因: {}", request.getTransNo(), throwable.getMessage());
        return buildFallbackResponse(request);
    }

    /**
     * 构建降级响应报文
     *
     * @param request 原始请求对象
     * @return 降级响应字符串（定长100字节）
     */
    private String buildFallbackResponse(As400RiskRequest request) {
        StringBuilder response = new StringBuilder(As400RiskResponse.TOTAL_LENGTH);
        response.append(As400Utils.padRight("999", As400RiskResponse.LENGTH_RETURN_CODE));
        response.append(As400Utils.padRight("99999", As400RiskResponse.LENGTH_RISK_SCORE));
        response.append(As400Utils.padRight("", As400RiskResponse.LENGTH_HIT_RULES));
        response.append(As400Utils.padRight("TIMEOUT", As400RiskResponse.LENGTH_SUGGESTION));
        response.append(As400Utils.padRight("", As400RiskResponse.LENGTH_RESERVED));
        return response.toString();
    }
}
