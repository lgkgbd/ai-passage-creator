package com.lgk.aipassagecreator.objectstorage.s3;

import com.lgk.aipassagecreator.objectstorage.IObjectManager;
import com.lgk.aipassagecreator.objectstorage.ObjectInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.File;
import java.io.InputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * S3 对象管理器实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class S3ObjectManager implements IObjectManager {
    
    private final S3ClientFactory s3ClientFactory;
    
    private S3Client getS3Client() {
        return s3ClientFactory.getS3Client();
    }
    
    @Override
    public void uploadObject(String bucketName, String objectName, String filePath) {
        uploadObject(bucketName, objectName, filePath, "application/octet-stream");
    }
    
    @Override
    public void uploadObject(String bucketName, String objectName, String filePath, String contentType) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new RuntimeException("文件不存在：" + filePath);
            }
            
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .contentType(contentType)
                    .build();
            
            getS3Client().putObject(putObjectRequest, RequestBody.fromFile(file));
            log.info("对象上传成功：{}/{}", bucketName, objectName);
        } catch (Exception e) {
            log.error("上传对象失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("上传对象失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void downloadObject(String bucketName, String objectName, String downloadPath) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            File downloadFile = new File(downloadPath);
            File parentDir = downloadFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            getS3Client().getObject(getObjectRequest, ResponseTransformer.toFile(downloadFile));
            log.info("对象下载成功：{}/{} -> {}", bucketName, objectName, downloadPath);
        } catch (Exception e) {
            log.error("下载对象失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("下载对象失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public InputStream downloadObjectAsStream(String bucketName, String objectName) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            // 直接返回输入流，不加载到内存
            InputStream inputStream = getS3Client().getObject(getObjectRequest);
            log.info("开始流式传输对象：{}/{}", bucketName, objectName);
            return inputStream;
        } catch (Exception e) {
            log.error("获取对象流失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("获取对象流失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void deleteObject(String bucketName, String objectName) {
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            getS3Client().deleteObject(deleteRequest);
            log.info("对象删除成功：{}/{}", bucketName, objectName);
        } catch (Exception e) {
            log.error("删除对象失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("删除对象失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public ObjectInfo getObjectInfo(String bucketName, String objectName) {
        try {
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            HeadObjectResponse response = getS3Client().headObject(headRequest);
            
            ObjectInfo info = new ObjectInfo();
            info.setObjectName(objectName);
            info.setSize(response.contentLength());
            info.setContentType(response.contentType());
            info.setEtag(response.eTag());
            
            if (response.lastModified() != null) {
                info.setLastModifiedTime(response.lastModified().toString());
            }
            
            return info;
        } catch (NoSuchKeyException e) {
            log.warn("对象不存在：{}/{}", bucketName, objectName);
            return null;
        } catch (Exception e) {
            log.error("获取对象信息失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("获取对象信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<ObjectInfo> listObjects(String bucketName, String prefix) {
        try {
            ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .build();
            
            ListObjectsV2Response response = getS3Client().listObjectsV2(listRequest);
            List<ObjectInfo> objectInfos = new ArrayList<>();
            
            for (S3Object s3Object : response.contents()) {
                ObjectInfo info = new ObjectInfo();
                info.setObjectName(s3Object.key());
                info.setSize(s3Object.size());
                if (s3Object.lastModified() != null) {
                    info.setLastModifiedTime(s3Object.lastModified().toString());
                }
                info.setEtag(s3Object.eTag());
                objectInfos.add(info);
            }
            
            return objectInfos;
        } catch (Exception e) {
            log.error("列出对象失败：{}", bucketName, e);
            throw new RuntimeException("列出对象失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean objectExists(String bucketName, String objectName) {
        try {
            HeadObjectRequest headRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            getS3Client().headObject(headRequest);
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            log.error("检查对象存在性失败：{}/{}", bucketName, objectName, e);
            return false;
        }
    }
    
    @Override
    public String getObjectUrl(String bucketName, String objectName) {
        try {
            GetUrlRequest getUrlRequest = GetUrlRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .build();
            
            return getS3Client().utilities().getUrl(getUrlRequest).toExternalForm();
        } catch (Exception e) {
            log.error("获取对象 URL 失败：{}/{}", bucketName, objectName, e);
            throw new RuntimeException("获取对象 URL 失败：" + e.getMessage(), e);
        }
    }
}
