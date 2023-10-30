package com.tansun.controller;

import com.tansun.batch.model.Address;
import com.tansun.batch.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/redisServer")
public class RedisServerController {

    @GetMapping("/set")
    public String set() throws IOException {
        Address address1 = new Address("1","0","0");
        Address address2 = new Address("2","0","0");
        Address address3 = new Address("2","0","0");

        User user = new User();
        user.getRows().add(address1);
        user.getRows().add(address2);
        user.getRows().add(address3);



//        jacksonRedisTemplate.opsForHash().put("userHash", "user",user);


        return "Value set in Redis using Java serialization";
    }

    @GetMapping("/get")
    public List<Address> get() {
        // 尝试使用Jackson2JsonRedisSerializer来反序列化
//        Object obj = redisTemplate.opsForHash().get("userHash", "user");
//        Object obj = jacksonRedisTemplate.opsForHash().get("userHash", "user");
//        if (null == obj){
//            Address address = new Address("","Where am I ?","");
//            List<Address> addressList = new ArrayList<>();
//            addressList.add(address);
//            return addressList;
//        }
//        return ((User) obj).getRows();
        return null;
    }
}

