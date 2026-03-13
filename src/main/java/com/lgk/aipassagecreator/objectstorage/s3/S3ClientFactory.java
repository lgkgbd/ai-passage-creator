package com.lgk.aipassagecreator.objectstorage.s3;

import com.lgk.aipassagecreator.config.MinioProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.S3Exception;

import jakarta.annotation.PostConstruct;
import java.net.URI;

/**
 * S3 客户端工厂
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class S3ClientFactory {
    
    private final MinioProperties minioProperties;
    
    private S3Client s3Client;
    
    @PostConstruct
    public void init() {
        if (minioProperties.getEndpoint() != null && !minioProperties.getEndpoint().isEmpty() && 
            minioProperties.getAccessKey() != null && !minioProperties.getAccessKey().isEmpty() && 
            minioProperties.getSecretKey() != null && !minioProperties.getSecretKey().isEmpty()) {
            log.info("初始化 MinIO S3 客户端...");
            log.info("端点：{}", minioProperties.getEndpoint());
            log.info("区域：{}", minioProperties.getRegion());
            this.s3Client = createS3Client();
        } else {
            log.warn("MinIO 配置不完整，S3 客户端未初始化");
        }
    }
    
    /**
     * 创建 S3 客户端
     */
    public S3Client createS3Client() {
        return S3Client.builder()
                .region(Region.of(minioProperties.getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(minioProperties.getAccessKey(), 
                                minioProperties.getSecretKey())))
                // 使用路径风格寻址 (MinIO 必需，避免 DNS 解析问题)
                .forcePathStyle(minioProperties.isPathStyleAccessEnabled())
                .applyMutation(builder -> {
                    // 如果配置了端点 (用于 MinIO 或其他 S3 兼容服务)
                    if (minioProperties.getEndpoint() != null && !minioProperties.getEndpoint().isEmpty()) {
                        builder.endpointOverride(URI.create(minioProperties.getEndpoint()));
                    }
                })
                .build();
    }
    
    /**
     * 获取 S3 客户端
     */
    public S3Client getS3Client() {
        return s3Client;
    }
    
    /**
     * 关闭客户端
     */
    public void close() {
        if (s3Client != null) {
            s3Client.close();
        }
    }
}
