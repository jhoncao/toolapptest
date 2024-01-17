package com.tansun.util.redis;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class LocalCache {
    private ConcurrentHashMap<Object, Object> cache = new ConcurrentHashMap<>();

    public void put(Object key, Object value) {
        cache.put(key, value);
    }

    public Object get(Object key) {
        return cache.get(key);
    }

    public void remove(Object key) {
        cache.remove(key);
    }

    public boolean containsKey(Object key) {
        return cache.containsKey(key);
    }

    public void clear() {
        cache.clear();
    }

    public Set<Object> getKeys() {
        return new HashSet<>(cache.keySet());
    }


    // 其他必要的方法...
}
