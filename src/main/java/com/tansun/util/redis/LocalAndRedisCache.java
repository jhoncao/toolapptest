package com.tansun.util.redis;

import org.springframework.cache.Cache;
import org.springframework.data.redis.cache.RedisCache;

import java.util.concurrent.Callable;

/**
 * 本地缓存和Redis缓存
 */
public class LocalAndRedisCache implements Cache {
    private final LocalCache localCache;
    private RedisCache redisCache;
    private TwoLevelCacheManager cacheManager;

    public LocalAndRedisCache(RedisCache redisCache, LocalCache localCache, TwoLevelCacheManager cacheManager) {
        this.redisCache = redisCache;
        this.localCache = localCache;
        this.cacheManager = cacheManager;
    }


    /**
     * 获取缓存名称
     * @return
     */
    @Override
    public String getName() {
        return redisCache.getName();
    }

    /**
     * 获取本地缓存
     * @return
     */
    @Override
    public Object getNativeCache() {
        return this;
    }

    /**
     * 根据key获取值
     * @param key the key whose associated value is to be returned
     * @return the value to which this cache maps the specified key
     */
    @Override
    public ValueWrapper get(Object key) {
        // 先检查本地缓存
        Object value = localCache.get(key);
        if (value != null) {
            return () -> value;
        }

        // 本地缓存没有则查询Redis缓存
        ValueWrapper valueWrapper = redisCache.get(key);
        if (valueWrapper != null) {
            localCache.put(key, valueWrapper.get());
        }
        return valueWrapper;
    }

    /**
     * 根据key获取值
     * @param key the key whose associated value is to be returned
     * @param valueLoader
     * @return
     * @param <T>
     */
    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
        // 类似get(Object key)，但是如果都没有，使用valueLoader加载
        Object value = localCache.get(key);
        if (value != null) {
            return (T) value;
        }

        T valueFromLoader;
        try {
            valueFromLoader = valueLoader.call();
            localCache.put(key, valueFromLoader);
            redisCache.put(key, valueFromLoader);
            return valueFromLoader;
        } catch (Exception e) {
            throw new ValueRetrievalException(key, valueLoader, e);
        }
    }


    /**
     * 根据key和value放入本地和Redis缓存，发布消息清除其他节点的本地缓存
     * @param key the key with which the specified value is to be associated
     * @param value the value to be associated with the specified key
     */
    @Override
    public void put(Object key, Object value) {
        localCache.put(key, value);
        redisCache.put(key, value);
        cacheManager.publishMessage(getName()); // 发布消息清除其他节点的本地缓存
    }

    /**
     * 根据key清理本地和Redis缓存，发布消息清除其他节点的本地缓存
     * @param key the key whose mapping is to be removed from the cache
     */
    @Override
    public void evict(Object key) {
        localCache.remove(key);
        redisCache.evict(key);
        cacheManager.publishMessage(getName());
    }

    /**
     * 根据key和类型从本地或Redis缓存获取值
     * @param key the key whose associated value is to be returned
     * @param type the required type of the returned value (may be
     * {@code null} to bypass a type check; in case of a {@code null}
     * value found in the cache, the specified type is irrelevant)
     * @return
     * @param <T>
     */
    @Override
    public <T> T get(Object key, Class<T> type) {
        // 首先尝试从本地缓存获取
        Object value = localCache.get(key);
        if (value != null && type != null && type.isInstance(value)) {
            return type.cast(value);
        }

        // 如果本地缓存没有，则尝试从Redis缓存获取
        return redisCache.get(key, type);
    }

    /**
     * 清除本地和Redis缓存
     */
    @Override
    public void clear() {
        // 清除本地缓存
        localCache.clear();

        // 清除Redis缓存
        redisCache.clear();
    }


    /**
     * 清除本地缓存
     */
    public void clearLocalCache() {
        localCache.clear();
    }
}
