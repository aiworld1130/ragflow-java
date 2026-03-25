package com.ragflow.redis;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes={RedisApplicationStarter.class})// 指定启动类
public class RedisApplicationStarterTest {

    @Autowired
    StringRedisTemplate stringRedisTemplate; //1

    @Test
    public void test() throws Exception {
        //设置一个key，商品的库存数量为10
        stringRedisTemplate.opsForValue().set("stock","10");
        System.out.println(stringRedisTemplate.opsForValue().get("stock"));
        Assertions.assertEquals("10", stringRedisTemplate.opsForValue().get("stock"));
        //Assert.assertEquals("10", stringRedisTemplate.opsForValue().get("stock"));
    }
}
