# AS400风控系统适配器SDK

基于Spring Boot的AS400风控系统适配器SDK，用于对接AS400风控接口。

## 功能特性

- **适配器模式**：将Java系统的请求转换为AS400定长报文格式
- **双实现支持**：支持OpenFeign和RestTemplate两种HTTP调用方式
- **自动配置**：Spring Boot自动装配，开箱即用
- **配置灵活**：所有参数可通过配置文件调整
- **熔断降级**：集成Resilience4j熔断机制
- **连接池管理**：Feign内置HttpClient连接池

## 技术栈

- Java 8
- Spring Boot 2.7.x
- Spring Cloud OpenFeign (可选)
- Resilience4j (可选)

## 项目结构

```
risk-control-sdk-parent/
├── risk-control-sdk/        # SDK核心模块
│   ├── src/main/java/com/bank/risk/
│   │   ├── adapter/         # 适配器层
│   │   ├── as400/           # AS400通信层
│   │   ├── config/          # 自动配置
│   │   └── model/           # 数据模型
│   └── src/main/resources/
│       └── META-INF/
│           ├── spring.factories
│           └── spring-configuration-metadata.json
└── risk-control-sdk-demo/   # 使用示例
```

## 快速开始

### 方式一：使用OpenFeign（推荐）

```xml
<dependency>
    <groupId>com.bank.risk</groupId>
    <artifactId>risk-control-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-circuitbreaker-resilience4j</artifactId>
</dependency>
<dependency>
    <groupId>io.github.openfeign</groupId>
    <artifactId>feign-httpclient</artifactId>
</dependency>
```

### 方式二：使用RestTemplate（默认）

```xml
<dependency>
    <groupId>com.bank.risk</groupId>
    <artifactId>risk-control-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置文件

```yaml
as400:
  risk:
    base-url: http://as400-gateway:7890    # AS400 HTTP网关地址
    connect-timeout: 5000                   # 连接超时(毫秒)
    read-timeout: 10000                     # 读取超时(毫秒)
    pool-size: 10                           # 连接池大小
    enabled: true                           # 是否启用
    check-endpoint: /api/risk/check         # 风控校验端点
    batch-name-endpoint: /api/risk/batch-name-check  # 批量名单查询端点

# Feign配置（使用Feign时）
feign:
  httpclient:
    enabled: true
    max-connections: ${as400.risk.pool-size}
    max-connections-per-route: ${as400.risk.pool-size}
  client:
    config:
      as400-risk-service:
        connectTimeout: ${as400.risk.connect-timeout}
        readTimeout: ${as400.risk.read-timeout}
        loggerLevel: FULL

# 熔断配置（使用Resilience4j时）
resilience4j:
  circuitbreaker:
    instances:
      as400RiskService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 10000
```

### 代码调用

```java
import com.bank.risk.adapter.As400RiskControlAdapter;
import com.bank.risk.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class YourService {

    private final As400RiskControlAdapter adapter;

    @Autowired
    public YourService(As400RiskControlAdapter adapter) {
        this.adapter = adapter;
    }

    public void checkRisk() {
        RiskCheckRequest request = RiskCheckRequest.builder()
                .transNo("TXN0000001")
                .accountNo("1234567890")
                .amount(new BigDecimal("1000.00"))
                .transType(TransType.TRANSFER)
                .channel(TransChannel.WEB)
                .counterPartyAccountNo("0987654321")
                .customerName("张三")
                .build();

        RiskCheckResult result = adapter.checkRisk(request);
        
        if (result.isPassed()) {
            // 交易通过
        } else {
            // 交易拒绝或需要审核
        }
    }
}
```

## AS400报文格式

### 请求报文（定长100字节）

| 位置 | 字段 | 长度 | 说明 |
|------|------|------|------|
| 1-10 | 交易流水号 | 10 | 左对齐，右补空格 |
| 11-20 | 账号 | 10 | 左对齐，右补空格 |
| 21-31 | 交易金额 | 11 | 右补0，分单位 |
| 32-39 | 交易时间 | 8 | HHmmssdd格式 |
| 40-42 | 交易类型 | 3 | 001=存款 002=取款 003=转账 |
| 43-52 | 对方账号 | 10 | 左对齐，右补空格 |
| 53-72 | 客户姓名 | 20 | 左对齐，右补空格 |
| 73-74 | 交易渠道 | 2 | 01=柜台 02=网银 03=手机 |
| 75-100 | 保留 | 26 | 空格填充 |

### 响应报文（定长100字节）

| 位置 | 字段 | 长度 | 说明 |
|------|------|------|------|
| 1-3 | 返回码 | 3 | 000=通过 001=拒绝 002=审核 |
| 4-8 | 风险评分 | 5 | 00000-99999 |
| 9-58 | 命中规则 | 50 | 逗号分隔的规则编号 |
| 59-68 | 建议 | 10 | PASS/REJECT/REVIEW |
| 69-100 | 保留 | 32 | 空格填充 |

## 配置项说明

| 配置项 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| as400.risk.base-url | String | http://localhost:7890 | AS400 HTTP网关地址 |
| as400.risk.host | String | localhost | 服务器地址(兼容) |
| as400.risk.port | int | 7890 | 服务端口(兼容) |
| as400.risk.connect-timeout | int | 5000 | 连接超时(毫秒) |
| as400.risk.read-timeout | int | 10000 | 读取超时(毫秒) |
| as400.risk.pool-size | int | 10 | 连接池大小 |
| as400.risk.enabled | boolean | true | 是否启用 |
| as400.risk.check-endpoint | String | /api/risk/check | 风控校验端点 |
| as400.risk.batch-name-endpoint | String | /api/risk/batch-name-check | 批量名单查询端点 |

## 扩展方式

### 自定义AS400服务实现

```java
@Component
public class CustomAs400RiskService implements As400RiskServiceInterface {
    
    @Override
    public String callRiskCheck(As400RiskRequest request) {
        // 自定义实现逻辑
        return response;
    }
}
```

### 自定义RestTemplate

```java
@Configuration
public class CustomRestTemplateConfig {
    
    @Bean("as400RestTemplate")
    public RestTemplate customRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        // 自定义配置（超时、拦截器等）
        return restTemplate;
    }
}
```

## 编译运行

```bash
# 编译
mvn clean compile

# 打包
mvn clean package

# 运行Demo
cd risk-control-sdk-demo
mvn spring-boot:run
```

## License

MIT License
