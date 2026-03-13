package com.lj.iot.framework.apilog.config;

import com.lj.iot.module.infra.api.logger.ApiAccessLogApi;
import com.lj.iot.module.infra.api.logger.ApiErrorLogApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * API 日志使用到 Feign 的配置项
 *
 * @author geliangbin
 */
@AutoConfiguration
@EnableFeignClients(clients = {ApiAccessLogApi.class, // 主要是引入相关的 API 服务
        ApiErrorLogApi.class})
public class LjApiLogRpcAutoConfiguration {
}
