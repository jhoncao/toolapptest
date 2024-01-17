package com.tansun.controller;

import com.tansun.model.batch.Address;
import com.tansun.model.batch.User;
import com.tansun.service.DistributedLockSimulation;
import com.tansun.util.redis.RedisClusterProbe;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import redis.clients.jedis.JedisCluster;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/redis")
@Slf4j
public class RedisController {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

//    @Resource
//    private DistributedLockService distributedLockService;

    @Resource
    private DistributedLockSimulation distributedLockSimulation;


//    @Resource
//    @Qualifier("jacksonRedisTemplate")
//    private RedisTemplate<String, Object> jacksonRedisTemplate;

    @Resource
    private JedisCluster jedisCluster;

    @Resource
    private RedisClusterProbe redisClusterProbe;

    /**
     * 将User对象存储到Redis中
     *
     * @return
     */
    @GetMapping("/set")
    public String set() {
        Address address1 = new Address("1", "0", "0");
        Address address2 = new Address("2", "0", "0");
        Address address3 = new Address("2", "0", "0");

        User user = new User();
        user.getRows().add(address1);
        user.getRows().add(address2);
        user.getRows().add(address3);


        // 使用Java的默认序列化机制来序列化User对象
//        ByteArrayOutputStream bos = new ByteArrayOutputStream();
//        ObjectOutputStream oos = new ObjectOutputStream(bos);
//        oos.writeObject(user);
//        oos.flush();
//        byte[] serializedUser = bos.toByteArray();
//        redisTemplate.opsForHash().put("userHash", "user",user);
        redisTemplate.opsForHash().put("userHash", "user", user);
        jedisCluster.set("jedis-key", "Hello from Jedis!");
        // 使用Java的默认序列化机制来序列化User对象

//        redisTemplate.execute((RedisCallback<Object>) connection -> {
//            connection.hSet("userHash".getBytes(), "user".getBytes(), serializedUser);
//            return null;
//        });

        return "Value set in Redis using Java serialization and JedisCluster";
    }

    /**
     * 从Redis中获取User对象
     *
     * @return
     */
    @GetMapping("/get")
    public String get() {
        // 尝试使用Jackson2JsonRedisSerializer来反序列化
        Object obj = redisTemplate.opsForHash().get("userHash", "user");
//        Object obj = jacksonRedisTemplate.opsForHash().get("userHash", "user");
        if (null == obj) {
            Address address = new Address("", "Where am I ?", "");
            List<Address> addressList = new ArrayList<>();
            addressList.add(address);
            return addressList.toString();
        }
        return ((User) obj).getRows() + "jedis values:" + jedisCluster.get("jedis-key");
    }

    /**
     * 探活
     *
     * @return
     */
    @GetMapping("/probe")
    public boolean probe() {
        return redisClusterProbe.exexuteClusterProbe();
    }

    /**
     * 分布式锁:模拟多线程并发获取锁
     *
     * @return
     */
    @GetMapping("/lock")
    public String lock() {
        int threadCount = Runtime.getRuntime().availableProcessors();
        try {
            distributedLockSimulation.simulateMultipleThreads(threadCount);
        } catch (InterruptedException e) {
            log.error("线程{}被中断", Thread.currentThread().getName(), e);
            return "线程" + Thread.currentThread().getName() + "被中断";
        }
        return "DistributedLock is done!";
    }
}

