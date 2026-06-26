package com.bank.risk.as400;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * AS400风控接口Feign客户端
 * 
 * 该接口定义了与AS400风控HTTP网关的通信协议，使用OpenFeign自动生成实现。
 * 
 * 配置说明：
 * - 服务名: as400-risk-service
 * - 基础URL: ${as400.risk.base-url}
 * - 超时配置: 通过Feign配置文件设置
 */
@FeignClient(name = "as400-risk-service", url = "${as400.risk.base-url}")
public interface As400RiskFeignClient {

    /**
     * 调用风控校验接口
     * 
     * 发送定长报文字符串到AS400风控网关，返回风控校验结果。
     *
     * @param request 定长报文字符串（100字节）
     * @return 响应实体，包含风控校验结果字符串
     */
    @PostMapping("${as400.risk.check-endpoint:/api/risk/check}")
    ResponseEntity<String> checkRisk(@RequestBody String request);

    /**
     * 调用批量名单查询接口
     * 
     * 批量查询交易流水号对应的风险名单信息。
     *
     * @param request 批量查询请求字符串
     * @return 响应实体，包含批量查询结果
     */
    @PostMapping("${as400.risk.batch-name-endpoint:/api/risk/batch-name-check}")
    ResponseEntity<String> batchNameCheck(@RequestBody String request);
}
