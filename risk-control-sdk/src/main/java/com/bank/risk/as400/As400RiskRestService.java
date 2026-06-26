package com.bank.risk.as400;

import com.bank.risk.config.As400Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

/**
 * AS400风控服务RestTemplate实现
 * 
 * 该类使用RestTemplate调用AS400风控接口，适用于未引入Spring Cloud OpenFeign的项目。
 * 作为默认实现，当Feign实现不存在时自动生效。
 * 
 * 实现逻辑：
 * 1. 将As400RiskRequest转换为定长报文字符串
 * 2. 通过RestTemplate发送POST请求到AS400 HTTP网关
 * 3. 接收响应并返回原始字符串
 * 4. 发生异常时返回降级响应
 */
public class As400RiskRestService implements As400RiskServiceInterface {

    private static final Logger log = LoggerFactory.getLogger(As400RiskRestService.class);

    private final RestTemplate restTemplate;
    private final As400Config as400Config;

    /**
     * 构造函数注入依赖
     *
     * @param restTemplate RestTemplate实例
     * @param as400Config AS400配置属性
     */
    public As400RiskRestService(RestTemplate restTemplate, As400Config as400Config) {
        this.restTemplate = restTemplate;
        this.as400Config = as400Config;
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
        String url = as400Config.getBaseUrl() + as400Config.getCheckEndpoint();

        log.info("AS400风控接口被调用(RestTemplate), 交易流水号: {}, URL: {}", request.getTransNo(), url);
        log.debug("AS400请求报文: [{}]", requestStr);

        try {
            String response = restTemplate.postForObject(url, requestStr, String.class);

            log.info("AS400风控接口返回, 交易流水号: {}, 返回码: {}",
                    request.getTransNo(), response != null && response.length() >= 3 ? response.substring(0, 3) : "UNKNOWN");
            log.debug("AS400响应报文: [{}]", response);

            return response;
        } catch (Exception e) {
            log.error("AS400风控接口调用失败, 交易流水号: {}", request.getTransNo(), e);
            return buildFallbackResponse(request);
        }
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
