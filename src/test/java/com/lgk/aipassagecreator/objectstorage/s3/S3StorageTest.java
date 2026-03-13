package com.lgk.aipassagecreator.objectstorage.s3;

import com.lgk.aipassagecreator.objectstorage.BucketInfo;
import com.lgk.aipassagecreator.objectstorage.IBucketManager;
import com.lgk.aipassagecreator.objectstorage.IObjectManager;
import com.lgk.aipassagecreator.objectstorage.ObjectInfo;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * S3 对象存储测试
 */
@Slf4j
@SpringBootTest
public class S3StorageTest {
    
    @Autowired
    private IBucketManager bucketManager;
    
    @Autowired
    private IObjectManager objectManager;
    
    @Test
    public void testCreateBucket() {
        String bucketName = "test-bucket-" + System.currentTimeMillis();
        try {
            bucketManager.createBucket(bucketName);
            log.info("桶创建成功：{}", bucketName);
            
            // 验证桶是否存在
            boolean exists = bucketManager.bucketExists(bucketName);
            assert exists : "桶应该存在";
            
        } catch (Exception e) {
            log.error("测试失败", e);
        } finally {
            // 清理：删除桶
            try {
                bucketManager.deleteBucket(bucketName);
                log.info("测试桶已删除：{}", bucketName);
            } catch (Exception e) {
                log.warn("删除测试桶失败：{}", bucketName, e);
            }
        }
    }
    
    @Test
    public void testListBuckets() {
        List<BucketInfo> buckets = bucketManager.listBuckets();
        log.info("桶列表：{}", buckets);
        assert buckets != null : "桶列表不应为 null";
    }
    
    @Test
    public void testUploadAndDownloadObject() {
        String bucketName = "test-bucket-" + System.currentTimeMillis();
        String objectName = "test-object.txt";
        
        try {
            // 创建桶
            bucketManager.createBucket(bucketName);
            
            // 创建临时文件
            java.nio.file.Path tempFile = java.nio.file.Files.createTempFile("test", ".txt");
            java.nio.file.Files.writeString(tempFile, "Hello S3!");
            
            // 上传对象
            objectManager.uploadObject(bucketName, objectName, tempFile.toString());
            log.info("对象上传成功：{}/{}", bucketName, objectName);
            
            // 获取对象信息
            ObjectInfo info = objectManager.getObjectInfo(bucketName, objectName);
            assert info != null : "对象信息不应为 null";
            log.info("对象信息：{}", info);
            
            // 下载对象
            java.nio.file.Path downloadPath = java.nio.file.Files.createTempFile("download", ".txt");
            objectManager.downloadObject(bucketName, objectName, downloadPath.toString());
            
            // 验证下载的内容
            String content = java.nio.file.Files.readString(downloadPath);
            assert "Hello S3!".equals(content) : "下载的内容应该匹配";
            log.info("对象下载成功，内容：{}", content);
            
            // 清理
            java.nio.file.Files.deleteIfExists(tempFile);
            java.nio.file.Files.deleteIfExists(downloadPath);
            
        } catch (Exception e) {
            log.error("测试失败", e);
        } finally {
            // 清理：删除桶
            try {
                bucketManager.deleteBucket(bucketName);
                log.info("测试桶已删除：{}", bucketName);
            } catch (Exception e) {
                log.warn("删除测试桶失败：{}", bucketName, e);
            }
        }
    }
}
