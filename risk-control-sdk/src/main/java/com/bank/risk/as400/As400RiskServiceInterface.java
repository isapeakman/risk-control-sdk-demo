package com.bank.risk.as400;

/**
 * AS400风控服务接口
 * 
 * 定义AS400风控服务的核心方法，提供统一的调用入口。
 * 该接口有两种实现：
 * - As400RiskService - 基于OpenFeign的实现（需引入spring-cloud-starter-openfeign）
 * - As400RiskRestService - 基于RestTemplate的实现（默认，无需额外依赖）
 * 
 * Spring Boot会根据类路径中的依赖自动选择合适的实现：
 * - 当OpenFeign依赖存在时，使用As400RiskService
 * - 当OpenFeign依赖不存在时，使用As400RiskRestService
 */
public interface As400RiskServiceInterface {

    /**
     * 调用AS400风控接口进行风险检查
     *
     * @param request AS400风控请求对象，包含风控检查所需的交易信息
     * @return 风控检查结果字符串，通常包含返回码和其他相关信息（定长100字节）
     */
    String callRiskCheck(As400RiskRequest request);
}
