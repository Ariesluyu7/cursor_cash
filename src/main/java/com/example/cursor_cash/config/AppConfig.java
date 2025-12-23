package com.example.cursor_cash.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

/**
 * 应用配置类
 */
@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppConfig {
    
    /**
     * JWT密钥
     */
    private String jwtSecret = "cursor_cash_secret_key_2024";
    
    /**
     * JWT过期时间（毫秒）
     */
    private Long jwtExpiration = 86400000L; // 24小时
    
    /**
     * 文件上传路径
     */
    private String uploadPath = "uploads/";
    
    /**
     * 允许的文件类型
     */
    private String[] allowedFileTypes = {"jpg", "jpeg", "png", "pdf", "doc", "docx", "xls", "xlsx"};
    
    /**
     * 最大文件大小（字节）
     */
    private Long maxFileSize = 10485760L; // 10MB
}
