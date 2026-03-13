package com.lj.iot.module.system.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicInteger;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.concurrent.TimeUnit;


@Slf4j
@Service
public class RedisUtils {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisTemplate redisTemplate;

    /**
     * 设置包含超时时间的key,value值
     */
    public void setString(String key, String value, long timeout) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置带默认超时时间保存的key,value值
     */
    public void setString(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }


    /**
     * 获得key对应value
     */
    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }


    /**
     * 设置包含超时时间的key,value值
     */
    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置带默认超时时间保存的key,value值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public <T> T get(String key) {

        switch (redisTemplate.type(key)) {
            case STRING:
                return (T) redisTemplate.opsForValue().get(key);
            case LIST:
                return (T) redisTemplate.opsForList().range(key, 0, -1);
            case SET:
                return (T) redisTemplate.opsForSet().members(key);
            case ZSET:
                return (T) redisTemplate.opsForZSet().range(key, 0, -1);
            case HASH:
                if (key.split("\\|").length != 2) {
                    return (T) redisTemplate.opsForHash().entries(key);
                }
                return (T) redisTemplate.opsForHash().get(key.split("\\|")[0], key.split("\\|")[1]);
        }
        return null;
    }

    /**
     * 删除缓存key
     */
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    /**
     * 批量删除key
     */
    public void delete(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            log.warn("Keys is nul or empty");
            return;
        }
        stringRedisTemplate.delete(keys);
    }

    /**
     * 自增值
     */
    public Integer selfIncreaseValue(String key) {
        Integer data = (new RedisAtomicInteger(key, stringRedisTemplate.getConnectionFactory())).incrementAndGet();
        return data;
    }

    /**
     * 获取剩余时间
     */
    public Long getExpire(String key) {
        return stringRedisTemplate.opsForValue().getOperations().getExpire(key);
    }

}
