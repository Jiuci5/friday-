package edu.friday.utils;

import org.springframework.stereotype.Component;
import org.springframework.data.redis.core.RedisTemplate;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
public class RedisCache<T> {

    @Resource
    private RedisTemplate<String, T> redisTemplate;

    /**
     * 将数据存储到 Redis 中，并设置过期时间
     *
     * @param key     Redis 键
     * @param value   存储的值
     * @param timeout 过期时间（单位：秒）
     * @param i
     */
    public void storeToken(String key, T value, long timeout, int i) {
        redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 从 Redis 中读取数据
     *
     * @param key Redis 键
     * @return 存储的值，如果键不存在则返回 null
     */
    public T getValue(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除 Redis 中的数据
     *
     * @param key Redis 键
     * @return 是否删除成功
     */
    public boolean deleteToken(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    /**
     * 检查 Redis 中是否存在指定的键
     *
     * @param key Redis 键
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 获取数据的剩余过期时间
     *
     * @param key Redis 键
     * @return 剩余过期时间（单位：秒），如果键不存在则返回 -2
     */
    public long getTokenExpiration(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }
}