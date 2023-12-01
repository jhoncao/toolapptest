package com.tansun.util.redis;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.exceptions.JedisConnectionException;
import redis.clients.jedis.exceptions.JedisException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * redis集群探活
 */
@Slf4j
@Service
public class RedisClusterProbe {
  @Value("${spring.redis.cluster.nodes}")
  private List<String> nodes;

  public String exexuteClusterProbe(){
    Set<HostAndPort> jedisClusterNodes = new HashSet<>();
    for (String node : nodes) {
      String[] parts = node.split(":");
      jedisClusterNodes.add(new HostAndPort(parts[0], Integer.parseInt(parts[1])));
    }

    int ORIGIN_NODE_COUNT = 3;
    int currentMasterNodeCount = 0;

    try (
            // 每次探活都重新创建集群对象
            JedisCluster jedisCluster = new JedisCluster(jedisClusterNodes)
    ){
      // 进行探活
      for (String node : jedisCluster.getClusterNodes().keySet()) {
        String[] nodeInfo = node.split(":");
        String host = nodeInfo[0];
        int port = Integer.parseInt(nodeInfo[1]);

        String info = jedisCluster.getClusterNodes().get(node).getResource().info();
        String[] infoLines = info.split("\n");
        String role = "";
        for (String line : infoLines) {
          if (line.startsWith("role:")) {
            role = line.split(":")[1].trim();
            break;
          }
        }

        if (role.equals("master")) {
          try (Jedis jedis = new Jedis(host, port)) {
            if (jedis.ping().equals("PONG")) {
              log.info("Master Node " + node + " is alive!");
              currentMasterNodeCount++;
            }
          } catch (JedisConnectionException e) {
            log.error("Master Node " + node + " is down!");
            log.error("Can't switch to Redis Server!");
          }
        }
      }
    } catch (JedisException ex) {
      log.error("JedisException: " + ex.getMessage(), ex);
      log.error("Can't switch to Redis Server!");
      return "Can't switch to Redis Server!";
    }

    if (currentMasterNodeCount < ORIGIN_NODE_COUNT) {
      log.error("当前在线主节点数未就绪!");
      log.error("Can't switch to Redis Server!");
      return "Can't switch to Redis Server!";
    }

    log.info("All active masternodes is ready!");
    log.info("You can switch to Redis Server!");
    return "You can switch to Redis Server!";
  }
}