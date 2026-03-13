package com.lgk.aipassagecreator.objectstorage.s3;

import com.lgk.aipassagecreator.objectstorage.IBucketManager;
import com.lgk.aipassagecreator.objectstorage.BucketInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * S3 桶管理器实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class S3BucketManager implements IBucketManager {
    
    private final S3ClientFactory s3ClientFactory;
    
    private S3Client getS3Client() {
        return s3ClientFactory.getS3Client();
    }
    
    @Override
    public void createBucket(String bucketName) {
        createBucket(bucketName, "us-east-1");
    }
    
    @Override
    public void createBucket(String bucketName, String region) {
        try {
            CreateBucketRequest createRequest = CreateBucketRequest.builder()
                    .bucket(bucketName)
                    .createBucketConfiguration(CreateBucketConfiguration.builder()
                            .locationConstraint(Region.of(region).id())
                            .build())
                    .build();
            
            getS3Client().createBucket(createRequest);
            log.info("桶创建成功：{}, 区域：{}", bucketName, region);
        } catch (BucketAlreadyExistsException e) {
            log.warn("桶已存在：{}", bucketName);
        } catch (Exception e) {
            log.error("创建桶失败：{}", bucketName, e);
            throw new RuntimeException("创建桶失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void deleteBucket(String bucketName) {
        try {
            // 首先删除桶中的所有对象
            List<S3Object> objects = listObjects(bucketName, null);
            for (S3Object object : objects) {
                deleteObject(bucketName, object.key());
            }
            
            DeleteBucketRequest deleteRequest = DeleteBucketRequest.builder()
                    .bucket(bucketName)
                    .build();
            
            getS3Client().deleteBucket(deleteRequest);
            log.info("桶删除成功：{}", bucketName);
        } catch (Exception e) {
            log.error("删除桶失败：{}", bucketName, e);
            throw new RuntimeException("删除桶失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean bucketExists(String bucketName) {
        try {
            HeadBucketResponse response = getS3Client().headBucket(
                    HeadBucketRequest.builder().bucket(bucketName).build());
            return true;
        } catch (NoSuchBucketException e) {
            return false;
        } catch (Exception e) {
            log.error("检查桶存在性失败：{}", bucketName, e);
            return false;
        }
    }
    
    @Override
    public BucketInfo getBucketInfo(String bucketName) {
        try {
            HeadBucketResponse response = getS3Client().headBucket(
                    HeadBucketRequest.builder().bucket(bucketName).build());
            
            BucketInfo info = new BucketInfo();
            info.setBucketName(bucketName);
            info.setCreationDate(Instant.now().toString());
            // HeadBucketResponse 没有 location 方法，使用 region 代替
            info.setLocation(getS3Client().serviceClientConfiguration().region().id());
            
            return info;
        } catch (Exception e) {
            log.error("获取桶信息失败：{}", bucketName, e);
            throw new RuntimeException("获取桶信息失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public List<BucketInfo> listBuckets() {
        try {
            ListBucketsResponse response = getS3Client().listBuckets();
            List<BucketInfo> bucketInfos = new ArrayList<>();
            
            for (Bucket bucket : response.buckets()) {
                BucketInfo info = new BucketInfo();
                info.setBucketName(bucket.name());
                info.setCreationDate(bucket.creationDate() != null ? 
                        bucket.creationDate().toString() : null);
                // Bucket 没有 location 方法，使用默认值
                info.setLocation("us-east-1");
                bucketInfos.add(info);
            }
            
            return bucketInfos;
        } catch (Exception e) {
            log.error("列出桶失败", e);
            throw new RuntimeException("列出桶失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void setBucketPolicy(String bucketName, String policy) {
        try {
            PutBucketPolicyRequest policyRequest = PutBucketPolicyRequest.builder()
                    .bucket(bucketName)
                    .policy(policy)
                    .build();
            
            getS3Client().putBucketPolicy(policyRequest);
            log.info("桶策略设置成功：{}", bucketName);
        } catch (Exception e) {
            log.error("设置桶策略失败：{}", bucketName, e);
            throw new RuntimeException("设置桶策略失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public String getBucketPolicy(String bucketName) {
        try {
            GetBucketPolicyRequest policyRequest = GetBucketPolicyRequest.builder()
                    .bucket(bucketName)
                    .build();
            
            GetBucketPolicyResponse response = getS3Client().getBucketPolicy(policyRequest);
            return response.policy();
        } catch (Exception e) {
            log.error("获取桶策略失败：{}", bucketName, e);
            throw new RuntimeException("获取桶策略失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void setBucketVersioning(String bucketName, boolean enabled) {
        try {
            String status = enabled ? "Enabled" : "Suspended";
            
            PutBucketVersioningRequest versioningRequest = PutBucketVersioningRequest.builder()
                    .bucket(bucketName)
                    .versioningConfiguration(VersioningConfiguration.builder()
                            .status(BucketVersioningStatus.ENABLED)
                            .build())
                    .build();
            
            getS3Client().putBucketVersioning(versioningRequest);
            log.info("桶版本控制设置成功：{}, 状态：{}", bucketName, status);
        } catch (Exception e) {
            log.error("设置桶版本控制失败：{}", bucketName, e);
            throw new RuntimeException("设置桶版本控制失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean getBucketVersioning(String bucketName) {
        try {
            GetBucketVersioningRequest versioningRequest = GetBucketVersioningRequest.builder()
                    .bucket(bucketName)
                    .build();
            
            GetBucketVersioningResponse response = getS3Client().getBucketVersioning(versioningRequest);
            return response.status() == BucketVersioningStatus.ENABLED;
        } catch (Exception e) {
            log.error("获取桶版本控制失败：{}", bucketName, e);
            return false;
        }
    }
    
    /**
     * 列出对象 (供删除桶时使用)
     */
    private List<S3Object> listObjects(String bucketName, String prefix) {
        ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                .bucket(bucketName)
                .prefix(prefix)
                .build();
        
        ListObjectsV2Response response = getS3Client().listObjectsV2(listRequest);
        return response.contents();
    }
    
    /**
     * 删除对象 (供删除桶时使用)
     */
    private void deleteObject(String bucketName, String key) {
        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        
        getS3Client().deleteObject(deleteRequest);
    }
}
