//package com.tansun.util.redis;
//
//import com.fasterxml.jackson.annotation.JsonInclude;
//import com.fasterxml.jackson.annotation.JsonTypeInfo;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.redis.connection.RedisClusterConfiguration;
//import org.springframework.data.redis.connection.RedisConnection;
//import org.springframework.data.redis.connection.RedisConnectionFactory;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.core.*;
//import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
//import org.springframework.data.redis.serializer.StringRedisSerializer;
//import org.springframework.test.context.ActiveProfiles;
//
//import java.util.List;
//
//import static org.mockito.Mockito.when;
//
///**
// * mock掉整个RedisTemplate
// */
//@ActiveProfiles("test")
//@Configuration
//public class RedisTemplateMocker {
//
//    @Value("${spring.redis.cluster.nodes}")
//    private List<String> nodes;
//
//    @Bean
//    public RedisTemplate redisTemplate() {
//        RedisClusterConfiguration clusterConfig = new RedisClusterConfiguration(nodes);
//        RedisConnectionFactory redisConnectionFactory = Mockito.mock(LettuceConnectionFactory.class);
//        new LettuceConnectionFactory(clusterConfig);
//        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
//        redisTemplate.setConnectionFactory(redisConnectionFactory);
//
//
//        // 使用Jackson2JsonRedisSerializer来序列化和反序列化Java对象
//        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);
//
//        ObjectMapper mapper = new ObjectMapper();
//        mapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
//        mapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
//
//        serializer.setObjectMapper(mapper);
//
//        redisTemplate.setKeySerializer(new StringRedisSerializer());
//        redisTemplate.setValueSerializer(serializer);
//        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
//        redisTemplate.setHashValueSerializer(serializer);
//
//
////        RedisTemplate redisTemplate = Mockito.mock(RedisTemplate.class);
//        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
//        SetOperations setOperations = Mockito.mock(SetOperations.class);
//        HashOperations hashOperations = redisTemplate.opsForHash();
//        ListOperations listOperations = redisTemplate.opsForList();
//        ZSetOperations zSetOperations = redisTemplate.opsForZSet();
//
//        when(redisTemplate.opsForSet()).thenReturn(setOperations);
//        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(redisTemplate.opsForHash()).thenReturn(hashOperations);
//        when(redisTemplate.opsForList()).thenReturn(listOperations);
//        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
//
//        RedisOperations redisOperations = Mockito.mock(RedisOperations.class);
//        RedisConnection redisConnection = Mockito.mock(RedisConnection.class);
////        RedisConnectionFactory redisConnectionFactory = Mockito.mock(RedisConnectionFactory.class);
//        when(redisTemplate.getConnectionFactory()).thenReturn(redisConnectionFactory);
//        when(valueOperations.getOperations()).thenReturn(redisOperations);
//        when(redisTemplate.getConnectionFactory().getConnection()).thenReturn(redisConnection);
//
//        return redisTemplate;
//    }
//}