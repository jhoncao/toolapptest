package com.tansun.util.redis;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;

/**
 * redis消息订阅者
 */
public class RedisMessageSubscriber implements MessageListener {

    private TwoLevelCacheManager cacheManager;
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 构造方法
     * @param cacheManager
     * @param redisTemplate
     */
    public RedisMessageSubscriber(TwoLevelCacheManager cacheManager, RedisTemplate<String, Object> redisTemplate) {
        this.cacheManager = cacheManager;
        this.redisTemplate = redisTemplate;
    }

    /**
     * Callback for processing received objects through Redis.
     * @param message message must not be {@literal null}.
     * @param pattern pattern matching the channel (if specified) - can be {@literal null}.
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = (String) redisTemplate.getValueSerializer().deserialize(message.getBody());
        cacheManager.receiver(body);
    }
}
