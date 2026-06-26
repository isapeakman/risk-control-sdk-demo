package com.bank.risk.config;

import com.bank.risk.as400.As400RiskFeignClient;
import com.bank.risk.as400.As400RiskRestService;
import com.bank.risk.as400.As400RiskService;
import com.bank.risk.as400.As400RiskServiceInterface;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

/**
 * AS400风控适配器自动配置类
 * 
 * 该配置类负责自动装配AS400风控适配器所需的所有Bean，包括：
 * - 配置属性类 As400Config
 * - RestTemplate Bean（用于非Feign模式）
 * - Feign客户端（当OpenFeign依赖存在时）
 * - AS400服务实现（Feign或RestTemplate模式）
 * 
 * 使用方式：
 * // 方式一：使用Feign（需引入spring-cloud-starter-openfeign）
 * @Autowired
 * private As400RiskControlAdapter adapter;
 *
 * // 方式二：使用RestTemplate（默认，无需额外依赖）
 * @Autowired
 * private As400RiskControlAdapter adapter;
 */
@Configuration
@EnableConfigurationProperties(As400Config.class)
@ConditionalOnClass(name = "com.bank.risk.as400.As400RiskServiceInterface")
@EnableFeignClients(basePackages = "com.bank.risk.as400")
public class As400RiskAutoConfiguration {

    /**
     * 创建AS400专用的RestTemplate Bean
     * 
     * 该Bean仅在没有名为"as400RestTemplate"的Bean时创建，允许用户自定义配置。
     *
     * @return RestTemplate实例
     */
    @Bean("as400RestTemplate")
    @ConditionalOnMissingBean(name = "as400RestTemplate")
    public RestTemplate as400RestTemplate() {
        return new RestTemplate();
    }

    /**
     * 创建基于Feign的AS400服务实现
     * 
     * 该Bean仅在OpenFeign类存在且As400RiskService Bean不存在时创建。
     * 当用户引入spring-cloud-starter-openfeign依赖时，自动使用Feign实现。
     *
     * @param feignClient Feign客户端实例
     * @return As400RiskService实例
     */
    @Bean
    @ConditionalOnClass(name = "org.springframework.cloud.openfeign.FeignClient")
    @ConditionalOnMissingBean(As400RiskService.class)
    public As400RiskService as400RiskFeignService(As400RiskFeignClient feignClient) {
        return new As400RiskService(feignClient);
    }

    /**
     * 创建基于RestTemplate的AS400服务实现（默认）
     * 
     * 该Bean作为主实现，仅在As400RiskServiceInterface Bean不存在时创建。
     * 当用户没有引入OpenFeign依赖时，自动使用RestTemplate实现。
     *
     * @param as400Config  AS400配置属性
     * @param restTemplate RestTemplate实例
     * @return As400RiskRestService实例
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean(As400RiskServiceInterface.class)
    public As400RiskServiceInterface as400RiskRestService(
            As400Config as400Config,
            @org.springframework.beans.factory.annotation.Qualifier("as400RestTemplate") RestTemplate restTemplate) {
        return new As400RiskRestService(restTemplate, as400Config);
    }
}
