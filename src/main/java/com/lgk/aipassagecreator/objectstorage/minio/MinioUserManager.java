package com.lgk.aipassagecreator.objectstorage.minio;

import com.lgk.aipassagecreator.config.McCommandUtil;
import com.lgk.aipassagecreator.config.MinioProperties;
import com.lgk.aipassagecreator.objectstorage.AccessKey;
import com.lgk.aipassagecreator.objectstorage.IUserManager;
import com.lgk.aipassagecreator.objectstorage.UserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * MinIO 用户管理器实现
 * 
 * 使用 MinIO Admin CLI (mc) 命令来管理用户，而不是 AWS IAM API
 * 
 * 前置要求:
 * 1. 安装 MinIO Client (mc): https://min.io/docs/minio/linux/reference/minio-mc.html
 * 2. 配置别名：mc alias set myminio http://localhost:9000 admin password
 * 
 * 安装命令:
 * - macOS: brew install minio/stable/minio-client
 * - Linux: wget https://dl.min.io/client/mc/release/linux-amd64/mc && chmod +x mc
 * - Windows: https://dl.min.io/client/mc/release/windows-amd64/mc.exe
 */
@Slf4j
@Service("minioUserManager")
@RequiredArgsConstructor
public class MinioUserManager implements IUserManager {
    
    private final MinioProperties minioProperties;
    
    @Override
    public AccessKey createUser(String userName) {
        log.info("使用 mc 命令创建 MinIO 用户：{}", userName);
        
        // 生成随机密码
        String password = generateRandomPassword();
        
        try {
            // 执行命令：mc admin user add myminio username password
            String[] command = {
                McCommandUtil.MC_COMMAND, "admin", "user", "add",
                McCommandUtil.MINIO_ALIAS,
                userName,
                password
            };
            
            McCommandUtil.executeCommand(command);
            
            log.info("用户创建成功：{}", userName);
            
            AccessKey accessKey = new AccessKey();
            accessKey.setAccessKeyId(userName);
            accessKey.setAccessKeySecret(password);
            accessKey.setStatus("Active");
            accessKey.setCreationDate(Instant.now().toString());
            
            return accessKey;
        } catch (Exception e) {
            log.error("创建用户失败：{}", userName, e);
            throw new RuntimeException("创建用户失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void deleteUser(String userName) {
        log.info("使用 mc 命令删除 MinIO 用户：{}", userName);
        
        try {
            // 执行命令：mc admin user remove myminio username
            String[] command = {
                McCommandUtil.MC_COMMAND, "admin", "user", "remove",
                McCommandUtil.MINIO_ALIAS,
                userName
            };
            
            McCommandUtil.executeCommand(command);
            
            log.info("用户删除成功：{}", userName);
        } catch (Exception e) {
            log.error("删除用户失败：{}", userName, e);
            throw new RuntimeException("删除用户失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<String> listUsers() {
        log.debug("使用 mc 命令列出 MinIO 用户");
        
        try {
            // 执行命令：mc admin user list myminio
            String[] command = {
                McCommandUtil.MC_COMMAND, "admin", "user", "list",
                McCommandUtil.MINIO_ALIAS
            };
            
            String output = McCommandUtil.executeCommandWithOutput(command);
            
            // 解析输出，提取用户名
            List<String> users = parseUserList(output);
            log.info("找到 {} 个用户", users.size());
            
            return users;
        } catch (Exception e) {
            log.error("列出用户失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public UserInfo getUserInfo(String userName) {
        log.info("使用 mc 命令获取 MinIO 用户信息：{}", userName);
        
        try {
            // 执行命令：mc admin user info myminio username
            String[] command = {
                McCommandUtil.MC_COMMAND, "admin", "user", "info",
                McCommandUtil.MINIO_ALIAS,
                userName
            };
            
            String output = McCommandUtil.executeCommandWithOutput(command);
            
            UserInfo userInfo = parseUserInfo(output, userName);
            log.info("获取用户信息成功：{}", userName);
            
            return userInfo;
        } catch (Exception e) {
            log.error("获取用户信息失败：{}", userName, e);
            throw new RuntimeException("获取用户信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public AccessKey createAccessKey(String userName) {
        log.warn("MinIO 用户已经通过用户名/密码认证，不需要单独的访问密钥");
        log.warn("如需重置密码，请先删除用户再重新创建");
        throw new UnsupportedOperationException(
            "MinIO 使用用户名/密码认证，不需要创建访问密钥。\n" +
            "如需重置凭证，请使用 deleteUser() 和 createUser() 方法"
        );
    }
    
    @Override
    public void deleteAccessKey(String userName, String accessKeyId) {
        log.warn("MinIO 不支持删除访问密钥，请使用 deleteUser() 删除整个用户");
        throw new UnsupportedOperationException(
            "MinIO 使用用户名/密码认证，请使用 deleteUser() 方法删除用户"
        );
    }
    
    @Override
    public List<AccessKey> listAccessKeys(String userName) {
        log.debug("MinIO 不支持访问密钥概念，返回空列表");
        return new ArrayList<>();
    }
    
    @Override
    public void attachUserPolicy(String userName, String policyName) {
        log.info("使用 mc 命令为用户附加策略：{} -> {}", userName, policyName);
        
        try {
            // 执行命令：mc admin policy set myminio policyname user=username
            String[] command = {
                McCommandUtil.MC_COMMAND, "admin", "policy", "set",
                McCommandUtil.MINIO_ALIAS,
                policyName,
                "user=" + userName
            };
            
            McCommandUtil.executeCommand(command);
            
            log.info("策略附加成功：{} -> {}", userName, policyName);
        } catch (Exception e) {
            log.error("附加策略失败：{} - {}", userName, policyName, e);
            throw new RuntimeException("附加策略失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void detachUserPolicy(String userName, String policyName) {
        log.info("MinIO 不支持直接分离策略，需要重新设置空策略或替换策略");
        throw new UnsupportedOperationException(
            "MinIO 不支持直接分离策略。请使用 attachUserPolicy() 设置其他策略来覆盖"
        );
    }
    
    @Override
    public void createPolicy(String policyName, String policyDocument) {
        log.info("使用 mc 命令创建策略：{}", policyName);
        
        try {
            // 将策略文档写入临时文件
            Path tempPolicyFile = Files.createTempFile("minio-policy-", ".json");
            Files.writeString(tempPolicyFile, policyDocument);
            
            try {
                // 执行命令：mc admin policy add myminio policyname policyfile.json
                String[] command = {
                    McCommandUtil.MC_COMMAND, "admin", "policy", "add",
                    McCommandUtil.MINIO_ALIAS,
                    policyName,
                    tempPolicyFile.toString()
                };
                
                McCommandUtil.executeCommand(command);
                
                log.info("策略创建成功：{}", policyName);
            } finally {
                // 清理临时文件
                Files.deleteIfExists(tempPolicyFile);
            }
        } catch (Exception e) {
            log.error("创建策略失败：{}", policyName, e);
            throw new RuntimeException("创建策略失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void deletePolicy(String policyName) {
        log.info("MinIO 不支持直接删除策略");
        throw new UnsupportedOperationException(
            "MinIO 不支持通过 CLI 删除策略，请在 MinIO 控制台手动删除"
        );
    }
    
    /**
     * 解析用户列表输出
     */
    private List<String> parseUserList(String output) {
        List<String> users = new ArrayList<>();
        
        if (output == null || output.trim().isEmpty()) {
            return users;
        }
        
        // mc admin user list 的输出格式:
        // username status statusTime
        // 我们只需要用户名
        
        String[] lines = output.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("└") && !trimmed.startsWith("┌") 
                && !trimmed.startsWith("─")) {
                
                // 提取第一列 (用户名)
                String[] parts = trimmed.split("\\s+");
                if (parts.length > 1) {
                    users.add(parts[1]);
                }
            }
        }
        
        return users;
    }
    
    /**
     * 解析用户信息输出
     */
    private UserInfo parseUserInfo(String output, String userName) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUserName(userName);
        userInfo.setUserId(userName);  // MinIO 中用户名就是 ID
        userInfo.setArn("arn:minio:iam::" + userName);
        userInfo.setCreationDate(Instant.now().toString());
        userInfo.setStatus("Active");
        
        // 简单解析，实际可以根据 output 内容提取更多信息
        if (output.contains("disabled") || output.contains("inactive")) {
            userInfo.setStatus("Inactive");
        }
        
        return userInfo;
    }
    
    /**
     * 生成随机密码
     */
    private String generateRandomPassword() {
        // 生成 16 位随机密码
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        SecureRandom random = new SecureRandom();
        
        StringBuilder password = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            password.append(characters.charAt(random.nextInt(characters.length())));
        }
        
        return password.toString();
    }
}
