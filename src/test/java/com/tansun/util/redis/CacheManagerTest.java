package com.tansun.util.redis;

import com.tansun.config.RedisConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

@SpringBootTest(classes = {RedisConfig.class})
@RunWith(SpringRunner.class)
public class CacheManagerTest {

    @Autowired
    private TwoLevelCacheManager cacheManager;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_NAME = "testCache";
    private static final String KEY = "testKey";
    private static final String VALUE = "testValue";

    @Before
    public void setup() {
        assertNotNull(cacheManager);
        assertNotNull(redisTemplate);

        // 清理可能存在的测试数据
        redisTemplate.opsForValue().getOperations().delete(KEY);
        cacheManager.getCache(CACHE_NAME).evict(KEY);
    }

    @Test
    public void testPutAndGetCache() {
        // 测试put和get方法
        cacheManager.getCache(CACHE_NAME).put(KEY, VALUE);
        assertEquals(VALUE, cacheManager.getCache(CACHE_NAME).get(KEY, String.class));
    }

    @Test
    public void testEvictCache() {
        // 测试evict方法
        cacheManager.getCache(CACHE_NAME).put(KEY, VALUE);
        cacheManager.getCache(CACHE_NAME).evict(KEY);
        assertNull(cacheManager.getCache(CACHE_NAME).get(KEY, String.class));
    }

    // 其他测试用例...
}
