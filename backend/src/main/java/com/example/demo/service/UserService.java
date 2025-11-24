package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.JwtUtils;
import com.example.demo.util.RedisUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RedisUtils redisUtils;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Value("${jwt.refresh-expiration}")
    private long jwtRefreshExpiration;

    // 用户注册
    public User registerUser(User user) {
        // 检查用户名和邮箱是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        return userRepository.save(user);
    }

    // 用户登录
    public Map<String, String> loginUser(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        
        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 生成token
        String token = jwtUtils.generateJwtToken(username);
        String refreshToken = jwtUtils.generateRefreshToken(username);
        
        // 存储到Redis
        redisUtils.setToken(username, token, jwtExpiration);
        redisUtils.setRefreshToken(username, refreshToken, jwtRefreshExpiration);
        
        Map<String, String> tokens = new HashMap<>();
        tokens.put("token", token);
        tokens.put("refreshToken", refreshToken);
        
        return tokens;
    }

    // 刷新token
    public Map<String, String> refreshToken(String username, String refreshToken) {
        // 验证refresh token
        String storedRefreshToken = redisUtils.getRefreshToken(username);
        if (storedRefreshToken == null || !storedRefreshToken.equals(refreshToken)) {
            throw new RuntimeException("无效的刷新token");
        }
        
        // 验证refresh token是否有效
        if (!jwtUtils.validateJwtToken(refreshToken)) {
            throw new RuntimeException("刷新token已过期");
        }
        
        // 生成新的token
        String newToken = jwtUtils.generateJwtToken(username);
        
        // 更新Redis中的token
        redisUtils.setToken(username, newToken, jwtExpiration);
        
        Map<String, String> tokens = new HashMap<>();
        tokens.put("token", newToken);
        
        return tokens;
    }

    // 退出登录
    public void logout(String username) {
        redisUtils.deleteToken(username);
        redisUtils.deleteRefreshToken(username);
    }

    // 验证token
    public boolean validateToken(String username, String token) {
        // 检查Redis中是否存在token
        String storedToken = redisUtils.getToken(username);
        if (storedToken == null) {
            return false;
        }
        
        // 检查token是否匹配
        if (!storedToken.equals(token)) {
            return false;
        }
        
        // 验证token是否有效
        return jwtUtils.validateJwtToken(token);
    }

    // 获取用户信息
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}