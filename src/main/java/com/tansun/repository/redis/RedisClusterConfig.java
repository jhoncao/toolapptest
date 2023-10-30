package com.tansun.repository.redis;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.JedisPoolConfig;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class RedisClusterConfig {

  @Autowired
  private RedisProperties redisProperties;

  @Bean
  public JedisCluster jedisCluster() {
    Set<HostAndPort> nodes = new HashSet<>();
    for (String node : redisProperties.getCluster().getNodes()) {
      String[] parts = node.split(":");
      nodes.add(new HostAndPort(parts[0], Integer.parseInt(parts[1])));
    }

    JedisPoolConfig poolConfig = new JedisPoolConfig();
    poolConfig.setMaxTotal(redisProperties.getJedis().getPool().getMaxActive());
    poolConfig.setMaxIdle(redisProperties.getJedis().getPool().getMaxIdle());
    poolConfig.setMinIdle(redisProperties.getJedis().getPool().getMinIdle());
    poolConfig.setMaxWaitMillis(redisProperties.getJedis().getPool().getMaxWait().toMillis());

    return new JedisCluster(nodes, redisProperties.getTimeout().getNano(), poolConfig);
  }
}