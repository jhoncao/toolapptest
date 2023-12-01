package com.tansun.util.redis;

import org.springframework.cache.Cache;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * 二级缓存管理器
 */
public class TwoLevelCacheManager extends RedisCacheManager {

    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 构造方法
     * @param cacheWriter
     * @param connectionFactory
     * @param redisTemplate
     */
    public TwoLevelCacheManager(RedisCacheWriter cacheWriter, RedisConnectionFactory connectionFactory, RedisTemplate<String, Object> redisTemplate) {
        super(cacheWriter, RedisCacheConfiguration.defaultCacheConfig());
        this.redisTemplate = redisTemplate;
    }

    /**
     * 构造方法
     * @param redisTemplate
     */
    public TwoLevelCacheManager(RedisTemplate<String, Object> redisTemplate) {
        super(RedisCacheWriter.nonLockingRedisCacheWriter(redisTemplate.getConnectionFactory()),
                RedisCacheConfiguration.defaultCacheConfig());
        this.redisTemplate = redisTemplate;
    }

    /**
     * 重写getCache方法
     * @param cache the Cache object to be added to this CacheManager
     * @return
     */
    @Override
    protected Cache decorateCache(Cache cache) {
        if (cache instanceof RedisCache) {
            return new LocalAndRedisCache((RedisCache) cache,this);
        }
        return cache;
    }

    /**
     * 发布消息
     * @param cacheName
     */
    public void publishMessage(String cacheName) {
        redisTemplate.convertAndSend("cacheChannel", cacheName);
    }


    /**
     * 接收消息
     * @param cacheName
     */
    public void receiver(String cacheName) {
        Cache cache = this.getCache(cacheName);
        if (cache != null && cache instanceof LocalAndRedisCache) {
            LocalAndRedisCache localAndRedisCache = (LocalAndRedisCache) cache;
            localAndRedisCache.clearLocalCache();
        }
    }


    // 其他必要的方法...
}
