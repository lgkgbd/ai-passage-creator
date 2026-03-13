package com.lgk.aipassagecreator.objectstorage;

import java.util.List;

/**
 * 用户管理器接口
 */
public interface IUserManager {
    
    /**
     * 创建用户
     * @param userName 用户名
     * @return 访问密钥信息
     */
    AccessKey createUser(String userName);
    
    /**
     * 删除用户
     * @param userName 用户名
     */
    void deleteUser(String userName);
    
    /**
     * 列出用户
     * @return 用户名列表
     */
    List<String> listUsers();
    
    /**
     * 获取用户信息
     * @param userName 用户名
     * @return 用户信息
     */
    UserInfo getUserInfo(String userName);
    
    /**
     * 为用户创建访问密钥
     * @param userName 用户名
     * @return 访问密钥信息
     */
    AccessKey createAccessKey(String userName);
    
    /**
     * 删除访问密钥
     * @param userName 用户名
     * @param accessKeyId 访问密钥 ID
     */
    void deleteAccessKey(String userName, String accessKeyId);
    
    /**
     * 列出用户的访问密钥
     * @param userName 用户名
     * @return 访问密钥列表
     */
    List<AccessKey> listAccessKeys(String userName);
    
    /**
     * 为用户附加策略
     * @param userName 用户名
     * @param policyName 策略名称
     */
    void attachUserPolicy(String userName, String policyName);
    
    /**
     * 为用户分离策略
     * @param userName 用户名
     * @param policyName 策略名称
     */
    void detachUserPolicy(String userName, String policyName);
    
    /**
     * 创建策略
     * @param policyName 策略名称
     * @param policyDocument 策略文档 (JSON)
     */
    void createPolicy(String policyName, String policyDocument);
    
    /**
     * 删除策略
     * @param policyName 策略名称
     */
    void deletePolicy(String policyName);
}
