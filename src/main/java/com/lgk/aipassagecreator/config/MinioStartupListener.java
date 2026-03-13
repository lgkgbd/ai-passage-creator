package com.lgk.aipassagecreator.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * MinIO 启动配置监听器
 * 
 * 在应用启动时自动配置 MinIO Client (mc) 别名
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MinioStartupListener {
    
    private final MinioProperties minioProperties;
    
    /**
     * 应用启动完成后执行
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("开始配置 MinIO Client 别名...");
        
        try {
            // 检查 mc 是否已安装
            if (!McCommandUtil.isMcInstalled()) {
                log.error("MinIO Client (mc) 未安装，请安装后再启动应用");
                log.error("安装指南：请参考 MINIO_CLI_USER_MANAGEMENT.md 文档");
                throw new IllegalStateException(
                    "MinIO Client (mc) 未安装。\n" +
                    "请运行：./scripts/install-minio-client.sh\n" +
                    "或参考文档：MINIO_CLI_USER_MANAGEMENT.md"
                );
            }
            
            // 检查是否已存在该别名
            boolean aliasExists = checkAliasExists();
            
            if (aliasExists) {
                log.info("MinIO 别名 '{}' 已存在，跳过配置", McCommandUtil.MINIO_ALIAS);
            } else {
                // 配置别名
                configureAlias();
            }
            
            // 测试连接
            testConnection();
            
            log.info("MinIO Client 别名配置完成");
            
        } catch (Exception e) {
            log.error("配置 MinIO 别名失败：{}", e.getMessage(), e);
            throw new RuntimeException("配置 MinIO 别名失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 检查别名是否已存在
     */
    private boolean checkAliasExists() {
        try {
            String[] command = {
                McCommandUtil.MC_COMMAND,
                "alias",
                "list"
            };
            String output = McCommandUtil.executeCommandWithOutput(command, false);
            
            // 检查输出中是否包含别名
            return output != null && output.contains(McCommandUtil.MINIO_ALIAS);
        } catch (Exception e) {
            log.debug("检查别名失败：{}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 配置 MinIO 别名
     */
    private void configureAlias() {
        log.info("正在配置 MinIO 别名：{}", McCommandUtil.MINIO_ALIAS);
        log.info("端点：{}", minioProperties.getEndpoint());
        log.info("访问密钥：{}", minioProperties.getAccessKey());
        
        String[] command = {
            McCommandUtil.MC_COMMAND,
            "alias",
            "set",
            McCommandUtil.MINIO_ALIAS,
            minioProperties.getEndpoint(),
            minioProperties.getAccessKey(),
            minioProperties.getSecretKey()
        };
        
        try {
            int exitCode = McCommandUtil.executeCommand(command, true);
            
            if (exitCode == 0) {
                log.info("MinIO 别名配置成功：{}", McCommandUtil.MINIO_ALIAS);
            } else {
                throw new RuntimeException("配置 MinIO 别名失败，退出码：" + exitCode);
            }
        } catch (Exception e) {
            throw new RuntimeException("配置 MinIO 别名失败：" + e.getMessage(), e);
        }
    }
    
    /**
     * 测试 MinIO 连接
     */
    private void testConnection() {
        log.info("测试 MinIO 连接...");
        
        try {
            String[] command = {
                McCommandUtil.MC_COMMAND,
                "admin",
                "info",
                McCommandUtil.MINIO_ALIAS
            };
            
            int exitCode = McCommandUtil.executeCommand(command, false);
            
            if (exitCode == 0) {
                log.info("MinIO 连接测试成功");
            } else {
                throw new RuntimeException("MinIO 连接测试失败，退出码：" + exitCode);
            }
        } catch (Exception e) {
            log.error("MinIO 连接测试失败：{}", e.getMessage());
            throw new RuntimeException("无法连接到 MinIO 服务：" + e.getMessage(), e);
        }
    }
}
