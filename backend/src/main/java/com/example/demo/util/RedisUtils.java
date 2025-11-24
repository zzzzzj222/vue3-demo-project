package com.example.demo.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 存储token到Redis
    public void setToken(String username, String token, long expiration) {
        String key = "token:" + username;
        redisTemplate.opsForValue().set(key, token, expiration, TimeUnit.MILLISECONDS);
    }

    // 从Redis获取token
    public String getToken(String username) {
        String key = "token:" + username;
        return redisTemplate.opsForValue().get(key);
    }

    // 删除token
    public void deleteToken(String username) {
        String key = "token:" + username;
        redisTemplate.delete(key);
    }

    // 刷新token有效期
    public void refreshTokenExpiration(String username, long expiration) {
        String key = "token:" + username;
        if (redisTemplate.hasKey(key)) {
            redisTemplate.expire(key, expiration, TimeUnit.MILLISECONDS);
        }
    }

    // 检查token是否存在
    public boolean hasToken(String username) {
        String key = "token:" + username;
        return redisTemplate.hasKey(key);
    }

    // 存储刷新token
    public void setRefreshToken(String username, String refreshToken, long expiration) {
        String key = "refresh_token:" + username;
        redisTemplate.opsForValue().set(key, refreshToken, expiration, TimeUnit.MILLISECONDS);
    }

    // 获取刷新token
    public String getRefreshToken(String username) {
        String key = "refresh_token:" + username;
        return redisTemplate.opsForValue().get(key);
    }

    // 删除刷新token
    public void deleteRefreshToken(String username) {
        String key = "refresh_token:" + username;
        redisTemplate.delete(key);
    }
}