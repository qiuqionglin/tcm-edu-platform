package org.clzql.spring_admin;

import org.clzql.spring_admin.start.SpringAdminApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@SpringBootTest(classes = SpringAdminApplication.class)
class SpringAdminApplicationTests {


    @Autowired
    private RedisTemplate<String,Object> redisTemplate;
    @Test
    void contextLoads() {
    }
    @Test
    public void testStrings(){
        String key="user";
        redisTemplate.opsForValue().set(key,"qiuqionglin",30, TimeUnit.MINUTES);
        System.out.println(redisTemplate.opsForValue().get(key));

    }
    @Test
    public void testHash(){
        String key="hash";
        Map<String,Object> map=new HashMap<>();
        map.put("name","qiuqionglin");
        map.put("age",18);
        redisTemplate.opsForHash().putAll(key,map);
        System.out.println(redisTemplate.opsForHash().get(key,"name"));
    }


}
