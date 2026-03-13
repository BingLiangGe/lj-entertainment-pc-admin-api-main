package com.lj.iot.framework.file.config;

import com.lj.iot.framework.file.core.client.FileClientFactory;
import com.lj.iot.framework.file.core.client.FileClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 文件配置类
 *
 * @author geliangbin
 */
@AutoConfiguration
public class LjFileAutoConfiguration {

    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
