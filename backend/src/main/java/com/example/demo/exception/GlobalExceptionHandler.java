package com.example.demo.exception;

import com.example.demo.utils.CryptoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @Autowired
    private CryptoUtils cryptoUtils;

    // 处理自定义业务异常
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(BusinessException ex, WebRequest request) {
        // 记录异常信息，但不记录敏感数据
        logger.warning("业务异常: " + ex.getMessage());
        
        Map<String, String> responseBody = new HashMap<>();
        responseBody.put("message", ex.getMessage());
        
        // 加密错误响应
        String encryptedResponse = cryptoUtils.encrypt(responseBody.toString().replaceAll("\\{|", "").replaceAll("}", "").replaceAll("=", ": "));
        
        return new ResponseEntity<>(encryptedResponse, HttpStatus.BAD_REQUEST);
    }

    // 处理安全相关异常
    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<?> handleSecurityException(SecurityException ex, WebRequest request) {
        // 安全异常日志不记录详细信息，避免暴露安全漏洞
        logger.severe("安全异常发生");
        
        // 不返回详细的错误信息给前端
        String encryptedResponse = cryptoUtils.encrypt("{\"message\":\"操作未授权或令牌无效\"}");
        
        return new ResponseEntity<>(encryptedResponse, HttpStatus.UNAUTHORIZED);
    }

    // 处理通用异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(Exception ex, WebRequest request) {
        // 记录详细异常日志用于调试
        logger.severe("发生未预期异常: " + ex.getMessage());
        ex.printStackTrace();
        
        // 返回通用错误信息，不暴露系统细节
        String encryptedResponse = cryptoUtils.encrypt("{\"message\":\"系统繁忙，请稍后再试\"}");
        
        return new ResponseEntity<>(encryptedResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}