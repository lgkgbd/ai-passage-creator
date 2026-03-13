package com.lgk.aipassagecreator.objectstorage;

/**
 * 对象存储服务接口
 */
public interface IObjectStorageService {
    
    /**
     * 上传对象
     * @param bucketName 桶名
     * @param objectName 对象名
     * @param filePath 文件路径
     */
    void uploadObject(String bucketName, String objectName, String filePath);
    
    /**
     * 下载对象
     * @param bucketName 桶名
     * @param objectName 对象名
     * @param downloadPath 下载路径
     */
    void downloadObject(String bucketName, String objectName, String downloadPath);
    
    /**
     * 下载对象为输入流（用于实时传输给前端）
     * @param bucketName 桶名
     * @param objectName 对象名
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
}
