package com.lj.iot.framework.env.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 环境配置
 *
 * @author geliangbin
 */
@ConfigurationProperties(prefix = "lj.env")
@Data
public class EnvProperties {

    public static final String TAG_KEY = "lj.env.tag";

    /**
     * 环境标签
     */
    private String tag;

}
