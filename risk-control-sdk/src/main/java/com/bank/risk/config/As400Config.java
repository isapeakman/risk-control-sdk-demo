package com.bank.risk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AS400风控系统配置属性类
 * 
 * 使用@ConfigurationProperties注解自动绑定配置文件中的属性，前缀为"as400.risk"。
 * 
 * 配置示例（application.yml）：
 * as400:
 *   risk:
 *     base-url: http://as400-gateway:7890
 *     connect-timeout: 5000
 *     read-timeout: 10000
 *     pool-size: 10
 *     enabled: true
 *     check-endpoint: /api/risk/check
 */
@Data
@Component
@ConfigurationProperties(prefix = "as400.risk")
public class As400Config {

    /**
     * AS400 HTTP网关基础URL
     * 
     * 格式：http://host:port
     * 默认值：http://localhost:7890
     */
    private String baseUrl = "http://localhost:7890";

    /**
     * AS400服务器地址(兼容配置)
     * 
     * 当baseUrl未配置时使用此值构建URL
     * 默认值：localhost
     */
    private String host = "localhost";

    /**
     * AS400服务端口(兼容配置)
     * 
     * 当baseUrl未配置时使用此值构建URL
     * 默认值：7890
     */
    private int port = 7890;

    /**
     * 连接超时时间(毫秒)
     * 
     * 建立TCP连接的最大等待时间
     * 默认值：5000（5秒）
     */
    private int connectTimeout = 5000;

    /**
     * 读取超时时间(毫秒)
     * 
     * 从服务器读取响应的最大等待时间
     * 默认值：10000（10秒）
     */
    private int readTimeout = 10000;

    /**
     * 连接池大小
     * 
     * HTTP连接池的最大连接数
     * 默认值：10
     */
    private int poolSize = 10;

    /**
     * 是否启用AS400风控服务
     * 
     * 设置为false时，适配器将不进行实际的风控调用
     * 默认值：true
     */
    private boolean enabled = true;

    /**
     * 风控校验端点路径
     * 
     * 相对于baseUrl的路径，用于风控校验接口
     * 默认值：/api/risk/check
     */
    private String checkEndpoint = "/api/risk/check";

    /**
     * 批量名单查询端点路径
     * 
     * 相对于baseUrl的路径，用于批量名单查询接口
     * 默认值：/api/risk/batch-name-check
     */
    private String batchNameEndpoint = "/api/risk/batch-name-check";
}
