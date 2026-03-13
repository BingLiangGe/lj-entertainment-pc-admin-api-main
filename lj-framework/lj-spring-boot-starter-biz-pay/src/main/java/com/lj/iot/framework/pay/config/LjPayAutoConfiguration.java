package com.lj.iot.framework.pay.config;

import com.lj.iot.framework.pay.core.client.PayClientFactory;
import com.lj.iot.framework.pay.core.client.impl.PayClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 支付配置类
 *
 * @author geliangbin
 */
@AutoConfiguration
public class LjPayAutoConfiguration {

    @Bean
    public PayClientFactory payClientFactory() {
        return new PayClientFactoryImpl();
    }

}
