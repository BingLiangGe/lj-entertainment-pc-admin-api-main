package com.lj.iot.framework.idempotent.config;

import com.lj.iot.framework.idempotent.core.aop.IdempotentAspect;
import com.lj.iot.framework.idempotent.core.keyresolver.impl.DefaultIdempotentKeyResolver;
import com.lj.iot.framework.idempotent.core.keyresolver.impl.ExpressionIdempotentKeyResolver;
import com.lj.iot.framework.idempotent.core.keyresolver.IdempotentKeyResolver;
import com.lj.iot.framework.idempotent.core.redis.IdempotentRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import com.lj.iot.framework.redis.config.LjRedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

@AutoConfiguration(after = LjRedisAutoConfiguration.class)
public class LjIdempotentConfiguration {

    @Bean
    public IdempotentAspect idempotentAspect(List<IdempotentKeyResolver> keyResolvers, IdempotentRedisDAO idempotentRedisDAO) {
        return new IdempotentAspect(keyResolvers, idempotentRedisDAO);
    }

    @Bean
    public IdempotentRedisDAO idempotentRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new IdempotentRedisDAO(stringRedisTemplate);
    }

    // ========== 各种 IdempotentKeyResolver Bean ==========

    @Bean
    public DefaultIdempotentKeyResolver defaultIdempotentKeyResolver() {
        return new DefaultIdempotentKeyResolver();
    }

    @Bean
    public ExpressionIdempotentKeyResolver expressionIdempotentKeyResolver() {
        return new ExpressionIdempotentKeyResolver();
    }

}
