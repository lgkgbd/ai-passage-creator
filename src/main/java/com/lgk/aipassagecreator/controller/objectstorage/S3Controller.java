package com.lgk.aipassagecreator.controller.objectstorage;

import com.lgk.aipassagecreator.common.BaseResponse;
import com.lgk.aipassagecreator.common.ResultUtils;
import com.lgk.aipassagecreator.objectstorage.BucketInfo;
import com.lgk.aipassagecreator.objectstorage.IBucketManager;
import com.lgk.aipassagecreator.objectstorage.ObjectInfo;
import com.lgk.aipassagecreator.objectstorage.UserInfo;
import com.lgk.aipassagecreator.objectstorage.AccessKey;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 对象存储控制器
 */
@Slf4j
@RestController
@RequestMapping("/s3")
@RequiredArgsConstructor
@Tag(name = "S3 对象存储管理", description = "对象、桶、用户管理接口")
public class S3Controller {
    
    private final IBucketManager bucketManager;
    private final com.lgk.aipassagecreator.objectstorage.IObjectManager objectManager;

    private final com.lgk.aipassagecreator.objectstorage.IUserManager userManager;
    
    @PostMapping("/bucket/create")
    @Operation(summary = "创建桶")
    public BaseResponse<String> createBucket(@RequestParam String bucketName,
                                             @RequestParam(required = false) String region) {
        if (region == null || region.isEmpty()) {
            bucketManager.createBucket(bucketName);
        } else {
            bucketManager.createBucket(bucketName, region);
        }
        return ResultUtils.success("桶创建成功：" + bucketName);
    }
    
    @DeleteMapping("/bucket/delete")
    @Operation(summary = "删除桶")
    public BaseResponse<String> deleteBucket(@RequestParam String bucketName) {
        bucketManager.deleteBucket(bucketName);
        return ResultUtils.success("桶删除成功：" + bucketName);
    }
    
    @GetMapping("/bucket/list")
    @Operation(summary = "列出所有桶")
    public BaseResponse<List<BucketInfo>> listBuckets() {
        List<BucketInfo> buckets = bucketManager.listBuckets();
        return ResultUtils.success(buckets);
    }
    
    @GetMapping("/bucket/info")
    @Operation(summary = "获取桶信息")
    public BaseResponse<BucketInfo> getBucketInfo(@RequestParam String bucketName) {
        BucketInfo info = bucketManager.getBucketInfo(bucketName);
        return ResultUtils.success(info);
    }
    
    @PostMapping("/object/upload")
    @Operation(summary = "上传对象")
    public BaseResponse<String> uploadObject(@RequestParam String bucketName,
                                             @RequestParam String objectName,
                                             @RequestParam("file") MultipartFile file) throws IOException {
        // 保存文件到临时目录
        Path tempDir = Files.createTempDirectory("s3-upload");
        Path filePath = tempDir.resolve(file.getOriginalFilename());
        file.transferTo(filePath);
        
        try {
            String contentType = file.getContentType();
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            objectManager.uploadObject(bucketName, objectName, filePath.toString(), contentType);
            return ResultUtils.success("对象上传成功：" + bucketName + "/" + objectName);
        } finally {
            // 清理临时文件
            Files.deleteIfExists(filePath);
            Files.deleteIfExists(tempDir);
        }
    }
    
    @GetMapping("/object/download")
    @Operation(summary = "下载对象（流式传输）")
    public ResponseEntity<InputStreamResource> downloadObject(@RequestParam String bucketName,
                                                               @RequestParam String objectName) {
        try {
            // 获取对象信息用于设置响应头
            ObjectInfo info = objectManager.getObjectInfo(bucketName, objectName);
            if (info == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 获取输入流（实时传输，不占用内存）
            InputStream inputStream = objectManager.downloadObjectAsStream(bucketName, objectName);
            InputStreamResource resource = new InputStreamResource(inputStream);
            
            // 提取文件名
            String fileName = objectName.contains("/") 
                    ? objectName.substring(objectName.lastIndexOf("/") + 1) 
                    : objectName;
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(info.getSize())
                    .body(resource);
        } catch (Exception e) {
            log.error("对象下载失败：{}/{}", bucketName, objectName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @DeleteMapping("/object/delete")
    @Operation(summary = "删除对象")
    public BaseResponse<String> deleteObject(@RequestParam String bucketName,
                                             @RequestParam String objectName) {
        objectManager.deleteObject(bucketName, objectName);
        return ResultUtils.success("对象删除成功：" + bucketName + "/" + objectName);
    }
    
    @GetMapping("/object/list")
    @Operation(summary = "列出对象")
    public BaseResponse<List<ObjectInfo>> listObjects(@RequestParam String bucketName,
                                                      @RequestParam(required = false) String prefix) {
        List<ObjectInfo> objects = objectManager.listObjects(bucketName, prefix);
        return ResultUtils.success(objects);
    }
    
    @GetMapping("/object/info")
    @Operation(summary = "获取对象信息")
    public BaseResponse<ObjectInfo> getObjectInfo(@RequestParam String bucketName,
                                                  @RequestParam String objectName) {
        ObjectInfo info = objectManager.getObjectInfo(bucketName, objectName);
        return ResultUtils.success(info);
    }
    
    @GetMapping("/object/url")
    @Operation(summary = "获取对象 URL")
    public BaseResponse<String> getObjectUrl(@RequestParam String bucketName,
                                             @RequestParam String objectName) {
        String url = objectManager.getObjectUrl(bucketName, objectName);
        return ResultUtils.success(url);
    }
    
    @PostMapping("/user/create")
    @Operation(summary = "创建用户")
    public BaseResponse<AccessKey> createUser(@RequestParam String userName) {
        AccessKey accessKey = userManager.createUser(userName);
        return ResultUtils.success(accessKey);
    }
    
    @DeleteMapping("/user/delete")
    @Operation(summary = "删除用户")
    public BaseResponse<String> deleteUser(@RequestParam String userName) {
        userManager.deleteUser(userName);
        return ResultUtils.success("用户删除成功：" + userName);
    }
    
    @GetMapping("/user/list")
    @Operation(summary = "列出用户 (注意：MinIO 不支持，返回空列表)")
    public BaseResponse<List<String>> listUsers() {
        List<String> users = userManager.listUsers();
        return ResultUtils.success(users);  // MinIO 返回空列表
    }
    
    @GetMapping("/user/info")
    @Operation(summary = "获取用户信息")
    public BaseResponse<UserInfo> getUserInfo(@RequestParam String userName) {
        UserInfo info = userManager.getUserInfo(userName);
        return ResultUtils.success(info);
    }
    
    @PostMapping("/user/access-key/create")
    @Operation(summary = "创建访问密钥")
    public BaseResponse<AccessKey> createAccessKey(@RequestParam String userName) {
        AccessKey accessKey = userManager.createAccessKey(userName);
        return ResultUtils.success(accessKey);
    }
    
    @DeleteMapping("/user/access-key/delete")
    @Operation(summary = "删除访问密钥")
    public BaseResponse<String> deleteAccessKey(@RequestParam String userName,
                                                @RequestParam String accessKeyId) {
        userManager.deleteAccessKey(userName, accessKeyId);
        return ResultUtils.success("访问密钥删除成功：" + accessKeyId);
    }
    
    @GetMapping("/user/access-key/list")
    @Operation(summary = "列出访问密钥")
    public BaseResponse<List<AccessKey>> listAccessKeys(@RequestParam String userName) {
        List<AccessKey> accessKeys = userManager.listAccessKeys(userName);
        return ResultUtils.success(accessKeys);
    }
}
