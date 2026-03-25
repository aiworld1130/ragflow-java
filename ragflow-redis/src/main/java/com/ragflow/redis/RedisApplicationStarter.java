package com.ragflow.redis;

import org.redisson.Redisson;
import org.redisson.config.Config;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RedisApplicationStarter {
    public static void main(String[] args) {
        SpringApplication.run(RedisApplicationStarter.class, args);
    }

    @Bean
    public Redisson redisson() {
        // 此为单机模式
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://192.168.222.129:16379")
                .setPassword("foobared")
                .setTimeout(3000)
                .setConnectionPoolSize(10)
                .setConnectionMinimumIdleSize(5);
        //构造Redisson
        return (Redisson) Redisson.create(config);
    }
}
