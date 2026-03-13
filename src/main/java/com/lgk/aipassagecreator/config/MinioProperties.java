package com.lgk.aipassagecreator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {
    
    /**
     * MinIO 端点 URL
     */
    private String endpoint;
    
    /**
     * 访问密钥 (用户名)
     */
    private String accessKey;
    
    /**
     * 密钥 (密码)
     */
    private String secretKey;
    
    /**
     * 区域
     */
    private String region = "us-east-1";
    
    /**
     * 默认桶名称
     */
    private String bucket;
    
    /**
     * 是否使用路径风格寻址 (MinIO 建议设置为 true)
     */
    private boolean pathStyleAccessEnabled = true;
}
