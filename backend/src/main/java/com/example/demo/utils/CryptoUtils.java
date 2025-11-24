package com.example.demo.utils;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class CryptoUtils {

    // 加密密钥（生产环境中应从环境变量或密钥管理系统获取）
    private static final String SECRET_KEY = "your-secret-key-here";
    private static final String INIT_VECTOR = "16-byte-iv-here";

    /**
     * 解密前端发送的AES-CBC加密数据
     * @param encryptedData 加密的数据字符串
     * @return 解密后的原始字符串
     */
    public String decrypt(String encryptedData) {
        try {
            // 创建AES密钥
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            
            // 创建初始化向量
            IvParameterSpec iv = new IvParameterSpec(
                    INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
            
            // 初始化解密器
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, iv);
            
            // Base64解码后解密
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("解密数据失败", e);
        }
    }

    /**
     * 加密数据（用于返回敏感数据给前端）
     * @param data 要加密的数据
     * @return 加密后的字符串
     */
    public String encrypt(String data) {
        try {
            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8), "AES");
            
            IvParameterSpec iv = new IvParameterSpec(
                    INIT_VECTOR.getBytes(StandardCharsets.UTF_8));
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, iv);
            
            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("加密数据失败", e);
        }
    }
    
    /**
     * 检查请求是否已加密
     * @param data 待检查的数据
     * @return 是否为加密数据
     */
    public boolean isEncrypted(String data) {
        // 简单检查：Base64字符串且不包含空格和换行符的通常可能是加密数据
        // 更准确的方法是尝试解密并验证结果是否为有效的JSON
        try {
            if (data == null || data.isEmpty()) {
                return false;
            }
            // 检查是否是有效的Base64格式
            Base64.getDecoder().decode(data);
            // 检查是否符合加密数据的特征
            return !data.contains(" ") && data.length() > 20;
        } catch (Exception e) {
            return false;
        }
    }
}