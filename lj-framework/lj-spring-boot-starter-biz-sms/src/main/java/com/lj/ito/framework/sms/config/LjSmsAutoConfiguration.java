package com.lj.ito.framework.sms.config;

import com.lj.ito.framework.sms.core.client.SmsClientFactory;
import com.lj.ito.framework.sms.core.client.impl.SmsClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 短信配置类
 *
 * @author geliangbin
 */
@AutoConfiguration
public class LjSmsAutoConfiguration {

    @Bean
    public SmsClientFactory smsClientFactory() {
        return new SmsClientFactoryImpl();
    }

}
