package com.ai.springai.conf;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

/**
 * @Author leezihong
 * @Date 2026/10/1 21:40
 * @Version 1.0
 * @description 因为redis向量库强制使用jedis，而spring data redis默认使用lettuce，所以这里配置jedisConnectionFactory
 */
@Configuration
public class RedisConfig {

    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private int port;

    @Value("${spring.data.redis.password}")
    private String password;

    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(host);
        config.setPort(port);
        if (password != null && !password.isEmpty()) {
            config.setPassword(RedisPassword.of(password));
        }
        return new JedisConnectionFactory(config);
    }

    @Bean
    public RedisClient jedisClient() {
        DefaultJedisClientConfig clientConfig = DefaultJedisClientConfig.builder()
                .password(password)
                .build();

        return RedisClient.builder()
                .hostAndPort(host, port)
                .clientConfig(clientConfig)
                .build();
    }
}
