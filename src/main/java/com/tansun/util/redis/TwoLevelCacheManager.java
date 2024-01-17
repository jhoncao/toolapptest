package com.tansun.util.redis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 二级缓存管理器
 */
@Slf4j
public class TwoLevelCacheManager extends RedisCacheManager {
    private ConcurrentHashMap<String, LocalCache> localCaches = new ConcurrentHashMap<>();

    private RedisTemplate<String, Object> redisTemplate;
    private AtomicBoolean isRedisAvailable = new AtomicBoolean(true);

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private RedisClusterProbe redisClusterProbe = new RedisClusterProbe();

    /**
     * 构造方法
     * @param redisTemplate
     */
    public TwoLevelCacheManager(RedisTemplate<String, Object> redisTemplate) {
        super(RedisCacheWriter.nonLockingRedisCacheWriter(redisTemplate.getConnectionFactory()),
                RedisCacheConfiguration.defaultCacheConfig());
        this.redisTemplate = redisTemplate;
        scheduler.scheduleAtFixedRate(this::syncLocalCacheWithRedis, 0, 3, TimeUnit.SECONDS);
        scheduler.scheduleAtFixedRate(this::checkRedisHealth, 0, 30, TimeUnit.SECONDS);
    }


    /**
     * 重写getCache方法
     * @param cache the Cache object to be added to this CacheManager
     * @return
     */
    @Override
    protected Cache decorateCache(Cache cache) {
        if (cache instanceof RedisCache) {
            String cacheName = cache.getName();
            LocalCache localCache = localCaches.computeIfAbsent(cacheName, k -> new LocalCache());
            return new LocalAndRedisCache((RedisCache) cache, localCache, this);
        }
        return cache;
    }

    public LocalCache getLocalCache(String cacheName) {
        return localCaches.get(cacheName);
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

    /**
     * 同步本地缓存和Redis缓存
     */
    public void syncLocalCacheWithRedis() {
        if (!isRedisAvailable.get()) {
            return; // 如果Redis不可用，跳过同步操作
        }

        try {
            for (Map.Entry<String, LocalCache> entry : localCaches.entrySet()) {
                String cacheName = entry.getKey();
                LocalCache localCache = entry.getValue();

                // 获取特定本地缓存的所有键
                for (Object key : localCache.getKeys()) {
                    try {
                        Object redisValue = redisTemplate.opsForValue().get(key);
                        localCache.put(key, redisValue);
                    } catch (Exception e) {
                        // 处理从Redis获取数据时的异常，避免影响其他键的同步
                        log.error("Error synchronizing key {} from Redis in cache {}", key, cacheName, e);
                    }
                }
            }
        } catch (Exception e) {
            isRedisAvailable.set(false); // 检测到Redis异常，更新状态
            log.error("Error synchronizing local cache with Redis", e);
        }
    }

    /**
     * 检查Redis是否可用
     */
    public void checkRedisHealth() {
        if (isRedisAvailable.get()) {
            return; // 如果Redis已经可用，跳过探活
        }

        try {
            isRedisAvailable.set(redisClusterProbe.exexuteClusterProbe()); // 如果操作成功，设置Redis为可用
        } catch (Exception ignored) {
            // 如果操作失败，保持Redis状态为不可用
        }
    }

    /**
     * 关闭定时任务
     */
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

}
