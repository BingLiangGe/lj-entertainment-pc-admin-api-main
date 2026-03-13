package com.lj.iot.module.system.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@Data
@ConfigurationProperties(prefix = "system.server")
public class DevProperties {

    private boolean useRedisCacheToken;

    private boolean useMagicSmsCode = true;

}
