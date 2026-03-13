package com.lgk.aipassagecreator.objectstorage;

import java.util.List;

/**
 * 对象管理器接口
 */
public interface IObjectManager {
    
    /**
     * 上传对象
     * @param bucketName 桶名
     * @param objectName 对象名
     * @param filePath 文件路径
     */
    void uploadObject(String bucketName, String objectName, String filePath);
    
    /**
     * 上传对象 (带内容类型)
     * @param bucketName 桶名
     * @param objectName 对象名
     * @param filePath 文件路径
     * @param contentType 内容类型
     */
    void uploadObject(String bucketName, String objectName, String filePath, String contentType);
    
    /**
     * 下载对象
     * @param bucketName 桶名
     * @param objectName 对象名
     * @param downloadPath 下载路径
     */
    void downloadObject(String bucketName, String objectName, String downloadPath);
    
    /**
     * 下载对象为输入流（用于实时传输给前端）
     *
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @return InputStream 对象输入流
     */
    java.io.InputStream downloadObjectAsStream(String bucketName, String objectName);
    
    /**
     * 删除对象
     * @param bucketName 桶名
     * @param objectName 对象名
     */
    void deleteObject(String bucketName, String objectName);
    
    /**
     * 获取对象信息
     * @param bucketName 桶名
     * @param objectName 对象名
     * @return 对象信息
     */
    ObjectInfo getObjectInfo(String bucketName, String objectName);
    
    /**
     * 列出对象
     * @param bucketName 桶名
     * @param prefix 前缀
     * @return 对象信息列表
     */
    List<ObjectInfo> listObjects(String bucketName, String prefix);
    
    /**
     * 检查对象是否存在
     * @param bucketName 桶名
     * @param objectName 对象名
     * @return 是否存在
     */
    boolean objectExists(String bucketName, String objectName);
    
    /**
     * 获取对象 URL
     * @param bucketName 桶名
     * @param objectName 对象名
     * @return 对象 URL
     */
    String getObjectUrl(String bucketName, String objectName);
}
