package com.tansun.util.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.incu6us.redis.mock.EnableRedisMockTemplate;
import com.tansun.config.RedisConfig;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnit;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.MockitoRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.test.context.junit4.AbstractJUnit4SpringContextTests;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doReturn;


//@SpringBootTest(classes = {RedisConfig.class})
//@RunWith(SpringJUnit4ClassRunner.class)
@RunWith(MockitoJUnitRunner.class) // 可以自动触发所有的@Mock注解对象的创建
//@EnableRedisMockTemplate
public class CacheManagerTest extends AbstractJUnit4SpringContextTests {

    @Spy
    @InjectMocks
    private TwoLevelCacheManager cacheManager;

    @Mock private RedisConnectionFactory redisConnectionFactory;

    @Mock private Jackson2JsonRedisSerializer<Object> valueSerializer;

    @Mock private StringRedisSerializer keySerializer;

    @Mock
    private StringRedisSerializer hashKeySerializer;

    @Mock
    private Jackson2JsonRedisSerializer<Object> hashValueSerializer;

    @Mock
    private ObjectMapper objectMapper;
//
    @Spy
    @InjectMocks
    private RedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

//    @Rule  // 可以自动触发所有的@Mock注解对象的创建
//    public MockitoRule mockitoRule = MockitoJUnit.rule();

//    private static final String CACHE_NAME = "testCache";
//    private static final String KEY = "testKey";
//    private static final String VALUE = "testValue";



    @Before
    public void setup() {
//        MockitoAnnotations.initMocks(this); //注解的方法运行前执行，触发所有的@Mock注解对象的创建
        doReturn(valueOperations).when(redisTemplate).opsForValue();
//        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cacheManager = new TwoLevelCacheManager(redisTemplate);

        assertNotNull(cacheManager);
        assertNotNull(redisTemplate);

    }

//    @Before
//    public void setup() {
//        assertNotNull(redisTemplate);
//
//    }

    @Test
    public void isRedisTemplateLoaded() {
        assertThat(redisTemplate).isNotNull();
    }

    @Test
    public void storeAndFind() {
        redisTemplate.opsForHash().put("test-key", "test-hash-key", "value123");
        assertThat(redisTemplate.opsForHash().get("test-key", "test-hash-key")).isEqualTo("value123");
    }

    @Test
    public void delete() {
        redisTemplate.opsForHash().put("test-key", "test-hash-key", "value123");
        redisTemplate.opsForHash().delete("test-key", "test-hash-key");

        assertThat(redisTemplate.opsForHash().get("test-key", "test-hash-key")).isNull();
    }

//    @Test
//    public void testPutAndGetCache() {
//        // 测试put和get方法
//        cacheManager.getCache(CACHE_NAME).put(KEY, VALUE);
//        assertEquals(VALUE, cacheManager.getCache(CACHE_NAME).get(KEY, String.class));
//    }

//    @Test
//    public void testEvictCache() {
//        // 测试evict方法
//        cacheManager.getCache(CACHE_NAME).put(KEY, VALUE);
//        cacheManager.getCache(CACHE_NAME).evict(KEY);
//        assertNull(cacheManager.getCache(CACHE_NAME).get(KEY, String.class));
//    }

//    @Test
//    public void testSyncLocalCacheWithRedis() {
//        // 假设的键值对
//        String testKey = "key";
//        String testValue = "value";
//
//        // 模拟Redis中的值
////        when(valueOperations.get(testKey)).thenReturn(testValue);
//        doReturn(testValue).when(valueOperations).get(testKey);
//
//        // 执行同步操作
//        cacheManager.syncLocalCacheWithRedis();
//
//        // 验证Redis中的值是否被查询
//        verify(valueOperations).get(testKey);
//
//        // 验证值是否同步到本地缓存
//        // 这里需要访问或模拟LocalCache以检查值
//        // ...
//    }

//    @Test
//    public void testCheckRedisHealth() {
//        // 模拟Redis不可用的情况
////        when(valueOperations.get(any())).thenThrow(new RuntimeException());
//        doReturn(null).when(valueOperations).get(any());
//        // 执行探活操作
//        cacheManager.checkRedisHealth();
//
//        // 验证Redis操作是否被尝试
//        verify(valueOperations).get(any());
//
//    }

//    @Test
//    public void testOnMessage() {
//        RedisMessageSubscriber subscriber = new RedisMessageSubscriber(cacheManager, redisTemplate);
//
//        // 构造一个模拟消息
//        String testMessage = "testMessage";
//        Message message = mock(Message.class);
////        when(message.getBody()).thenReturn(testMessage.getBytes());
//        doReturn(testMessage.getBytes()).when(message).getBody();
//        // 触发onMessage
//        subscriber.onMessage(message, null);
//    }

//    @After
//    public void cleanup() {
//        redisTemplate.opsForValue().getOperations().delete(KEY);
//    }

//    @After
//    public void cleanup() {
//        // 清理可能存在的测试数据
//        redisTemplate.opsForValue().getOperations().delete(KEY);
//        cacheManager.getCache(CACHE_NAME).evict(KEY);
//        cacheManager.shutdown();
//    }

    // 其他测试用例...
}
