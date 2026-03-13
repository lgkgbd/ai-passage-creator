package com.lgk.aipassagecreator.objectstorage;

import java.util.List;

/**
 * 桶管理器接口
 */
public interface IBucketManager {
    
    /**
     * 创建桶
     * @param bucketName 桶名称
     */
    void createBucket(String bucketName);
    
    /**
     * 创建桶 (带位置)
     * @param bucketName 桶名称
     * @param region 区域
     */
    void createBucket(String bucketName, String region);
    
    /**
     * 删除桶
     * @param bucketName 桶名称
     */
    void deleteBucket(String bucketName);
    
    /**
     * 检查桶是否存在
     * @param bucketName 桶名称
     * @return 是否存在
     */
    boolean bucketExists(String bucketName);
    
    /**
     * 获取桶信息
     * @param bucketName 桶名称
     * @return 桶信息
     */
    BucketInfo getBucketInfo(String bucketName);
    
    /**
     * 列出所有桶
     * @return 桶信息列表
     */
    List<BucketInfo> listBuckets();
    
    /**
     * 设置桶策略
     * @param bucketName 桶名称
     * @param policy 策略 JSON
     */
    void setBucketPolicy(String bucketName, String policy);
    
    /**
     * 获取桶策略
     * @param bucketName 桶名称
     * @return 策略 JSON
     */
    String getBucketPolicy(String bucketName);
    
    /**
     * 设置桶版本控制
     * @param bucketName 桶名称
     * @param enabled 是否启用
     */
    void setBucketVersioning(String bucketName, boolean enabled);
    
    /**
     * 获取桶版本控制状态
     * @param bucketName 桶名称
     * @return 是否启用
     */
    boolean getBucketVersioning(String bucketName);
}
