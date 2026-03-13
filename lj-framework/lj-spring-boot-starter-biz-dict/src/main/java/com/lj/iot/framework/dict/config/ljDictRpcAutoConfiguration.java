package com.lj.iot.framework.dict.config;

import com.lj.iot.module.system.api.dict.DictDataApi;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 字典用到 Feign 的配置项
 *
 * @author geliangbin
 */
@AutoConfiguration
@EnableFeignClients(clients = DictDataApi.class)
public class ljDictRpcAutoConfiguration {
}
