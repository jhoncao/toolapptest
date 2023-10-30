package com.tansun.util;

import lombok.extern.slf4j.Slf4j;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.exceptions.JedisConnectionException;
import redis.clients.jedis.exceptions.JedisException;

import java.util.HashSet;
import java.util.Set;

@Slf4j
public class RedisClusterProbe {

  public static void main(String[] args) {
    Set<HostAndPort> nodes = new HashSet<>();
    nodes.add(new HostAndPort("127.0.0.1", 7001));
    nodes.add(new HostAndPort("127.0.0.1", 7002));
    nodes.add(new HostAndPort("127.0.0.1", 7003));
    nodes.add(new HostAndPort("127.0.0.1", 7004));
    nodes.add(new HostAndPort("127.0.0.1", 7005));
    nodes.add(new HostAndPort("127.0.0.1", 7006));
    int ORIGIN_NODE_COUNT = 3;
    int currentMasterNodeCount = 0;

    try (
            // 每次探活都重新创建集群对象
            JedisCluster jedisCluster = new JedisCluster(nodes)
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
            log.error("不能切换到redis server!");
          }
        }
      }
    } catch (JedisException ex) {
      log.error("JedisException: " + ex.getMessage(), ex);
      log.error("不能切换到redis server!");
      return;
    }

    if (currentMasterNodeCount < ORIGIN_NODE_COUNT) {
      log.error("当前在线主节点数未就绪!");
      log.error("不能切换到redis server!");
    } else {
      log.info("当前在线主节点数已就绪!");
      log.info("可以切换到redis server!");
    }
  }
}