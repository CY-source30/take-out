package com.sky.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

// 标识这是一个 配置类
@Configuration
public class RedisTemplateConfig {

    // 自定义bean类
    /*spring底层会根据配置文件创建 redis的连接工厂
    然后 使用这个bean注解 注入
    接着创建一个新的redisTemplate
    给这个redisTemplate设置 这个连接工厂
    最后还要设置 将这个key进行序列化传递 以防止在redis里面key直接乱码
    * */
    @Bean
    public RedisTemplate redisTemplate (RedisConnectionFactory redisConnectionFactory) {
        // 创建新的RedisTemplate对象
        RedisTemplate redisTemplate = new RedisTemplate();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        return redisTemplate;
    }
}
