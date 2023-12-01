package com.tansun.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class DistributedLockService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Acquire lock
     *
     * @param key     The lock key in Redis
     * @param uuid    The UUID to verify ownership
     * @param timeout The lock expiration time
     * @param unit    The TimeUnit for the lock expiration
     * @return true if lock is acquired, otherwise false
     */
    public boolean acquireLock(String key, String uuid, long timeout, TimeUnit unit) {
        return redisTemplate.opsForValue().setIfAbsent(key, uuid, timeout, unit);
    }

    /**
     * Release lock
     *
     * @param lockKey The lock key in Redis
     * @param uuid    The UUID to verify ownership
     */
    public void releaseLock(String lockKey, String uuid) {
        /**
         *The Lua script checks the value of a given Redis key (KEYS[1])
         * and compares it to the expected UUID (ARGV[1]).
         * If they match, the script deletes the key.
         * If they don’t match, the script returns 0.
         */
        String script = "if redis.call('get',KEYS[1]) == ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end";
        redisTemplate.execute(new DefaultRedisScript<>(script, Long.class), Collections.singletonList(lockKey), uuid);
    }
}
