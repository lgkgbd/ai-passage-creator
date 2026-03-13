package com.lgk.aipassagecreator.objectstorage.s3;

import com.lgk.aipassagecreator.objectstorage.IObjectStorageService;
import com.lgk.aipassagecreator.objectstorage.ObjectInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.InputStream;

/**
 * S3 对象存储服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class S3ObjectStorageService implements IObjectStorageService {
    
    private final S3ObjectManager s3ObjectManager;
    
    @Override
    public void uploadObject(String bucketName, String objectName, String filePath) {
        s3ObjectManager.uploadObject(bucketName, objectName, filePath);
    }
    
    @Override
    public void downloadObject(String bucketName, String objectName, String downloadPath) {
        s3ObjectManager.downloadObject(bucketName, objectName, downloadPath);
    }
    
    @Override
    public InputStream downloadObjectAsStream(String bucketName, String objectName) {
        return s3ObjectManager.downloadObjectAsStream(bucketName, objectName);
    }
    
    @Override
    public void deleteObject(String bucketName, String objectName) {
        s3ObjectManager.deleteObject(bucketName, objectName);
    }
    
    @Override
    public ObjectInfo getObjectInfo(String bucketName, String objectName) {
        return s3ObjectManager.getObjectInfo(bucketName, objectName);
    }
}
