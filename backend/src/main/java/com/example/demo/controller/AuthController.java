package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import com.example.demo.utils.CryptoUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private CryptoUtils cryptoUtils;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody String encryptedData) {
        try {
            // 解密数据
            String decryptedData = cryptoUtils.isEncrypted(encryptedData) ? 
                    cryptoUtils.decrypt(encryptedData) : encryptedData;
            
            // 反序列化用户对象
            User user = objectMapper.readValue(decryptedData, User.class);
            
            User registeredUser = userService.registerUser(user);
            // 加密返回数据
            String encryptedResponse = cryptoUtils.encrypt(objectMapper.writeValueAsString(registeredUser));
            return ResponseEntity.ok(encryptedResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(cryptoUtils.encrypt("{\"message\":\"" + e.getMessage() + "\"}"));
        }
    }

    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody String encryptedData) {
        try {
            // 解密数据
            String decryptedData = cryptoUtils.isEncrypted(encryptedData) ? 
                    cryptoUtils.decrypt(encryptedData) : encryptedData;
            
            // 反序列化请求对象
            Map<String, String> loginRequest = objectMapper.readValue(decryptedData, Map.class);
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            Map<String, String> tokens = userService.loginUser(username, password);
            // 加密返回数据
            String encryptedResponse = cryptoUtils.encrypt(objectMapper.writeValueAsString(tokens));
            return ResponseEntity.ok(encryptedResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(cryptoUtils.encrypt("{\"message\":\"" + e.getMessage() + "\"}"));
        }
    }

    // 刷新token
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody String encryptedData) {
        try {
            // 解密数据
            String decryptedData = cryptoUtils.isEncrypted(encryptedData) ? 
                    cryptoUtils.decrypt(encryptedData) : encryptedData;
            
            // 反序列化请求对象
            Map<String, String> refreshRequest = objectMapper.readValue(decryptedData, Map.class);
            String username = refreshRequest.get("username");
            String refreshToken = refreshRequest.get("refreshToken");
            
            Map<String, String> newTokens = userService.refreshToken(username, refreshToken);
            // 加密返回数据
            String encryptedResponse = cryptoUtils.encrypt(objectMapper.writeValueAsString(newTokens));
            return ResponseEntity.ok(encryptedResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(cryptoUtils.encrypt("{\"message\":\"" + e.getMessage() + "\"}"));
        }
    }

    // 退出登录
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody String encryptedData) {
        try {
            // 解密数据
            String decryptedData = cryptoUtils.isEncrypted(encryptedData) ? 
                    cryptoUtils.decrypt(encryptedData) : encryptedData;
            
            // 反序列化请求对象
            Map<String, String> logoutRequest = objectMapper.readValue(decryptedData, Map.class);
            String username = logoutRequest.get("username");
            
            userService.logout(username);
            // 加密返回数据
            return ResponseEntity.ok(cryptoUtils.encrypt("{\"message\":\"退出成功\"}"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(cryptoUtils.encrypt("{\"message\":\"" + e.getMessage() + "\"}"));
        }
    }

    // 获取用户信息
    @GetMapping("/user")
    public ResponseEntity<?> getUserInfo(@RequestParam String username) {
        try {
            User user = userService.getUserByUsername(username);
            // 加密返回数据
            String encryptedResponse = cryptoUtils.encrypt(objectMapper.writeValueAsString(user));
            return ResponseEntity.ok(encryptedResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(cryptoUtils.encrypt("{\"message\":\"" + e.getMessage() + "\"}"));
        }
    }
}