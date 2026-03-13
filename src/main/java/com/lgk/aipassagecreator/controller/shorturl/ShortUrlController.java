package com.lgk.aipassagecreator.controller.shorturl;

import com.lgk.aipassagecreator.common.BaseResponse;
import com.lgk.aipassagecreator.common.ResultUtils;
import com.lgk.aipassagecreator.objectstorage.IObjectStorageService;
import com.lgk.aipassagecreator.objectstorage.ObjectInfo;
import com.lgk.aipassagecreator.shorturl.IShortUrlService;
import com.lgk.aipassagecreator.shorturl.ShortUrlInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.List;

/**
 * 短链管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/shorturl")
@RequiredArgsConstructor
@Tag(name = "短链管理", description = "MinIO 对象短链映射管理")
public class ShortUrlController {
    
    private final IShortUrlService shortUrlService;
    private final IObjectStorageService objectStorageService;
    
    @PostMapping("/create")
    @Operation(summary = "创建对象短链")
    public BaseResponse<ShortUrlInfo> createShortUrl(
            @RequestParam String bucketName,
            @RequestParam String objectName,
            @RequestParam(required = false) String customCode,
            @RequestParam(required = false) Long expireSeconds) {
        
        try {
            // 验证对象是否存在
            ObjectInfo objectInfo = objectStorageService.getObjectInfo(bucketName, objectName);
            if (objectInfo == null) {
                return (BaseResponse<ShortUrlInfo>) ResultUtils.error(404, "对象不存在：" + bucketName + "/" + objectName);
            }
            
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(bucketName, objectName, customCode, expireSeconds);
            return ResultUtils.success(shortUrlInfo);
        } catch (IllegalArgumentException e) {
            return (BaseResponse<ShortUrlInfo>) ResultUtils.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("创建短链失败：{}/{}, customCode={}", bucketName, objectName, customCode, e);
            return (BaseResponse<ShortUrlInfo>) ResultUtils.error(500, "创建短链失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/info")
    @Operation(summary = "获取短链信息")
    public BaseResponse<ShortUrlInfo> getShortUrlInfo(@RequestParam String shortCode) {
        ShortUrlInfo shortUrlInfo = shortUrlService.getShortUrlInfo(shortCode);
        if (shortUrlInfo == null) {
            return (BaseResponse<ShortUrlInfo>) ResultUtils.error(404, "短链不存在或已过期/禁用");
        }
        return ResultUtils.success(shortUrlInfo);
    }
    
    @DeleteMapping("/delete")
    @Operation(summary = "删除短链")
    public BaseResponse<String> deleteShortUrl(@RequestParam String shortCode) {
        try {
            shortUrlService.deleteShortUrl(shortCode);
            return ResultUtils.success("短链删除成功：" + shortCode);
        } catch (Exception e) {
            log.error("删除短链失败：{}", shortCode, e);
            return (BaseResponse<String>) ResultUtils.error(500, "删除短链失败：" + e.getMessage());
        }
    }
    
    @PutMapping("/enable")
    @Operation(summary = "启用/禁用短链")
    public BaseResponse<String> setShortUrlEnabled(
            @RequestParam String shortCode,
            @RequestParam boolean enabled) {
        try {
            shortUrlService.setShortUrlEnabled(shortCode, enabled);
            return ResultUtils.success("短链已" + (enabled ? "启用" : "禁用") + ": " + shortCode);
        } catch (IllegalArgumentException e) {
            return (BaseResponse<String>) ResultUtils.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("设置短链状态失败：{}", shortCode, e);
            return (BaseResponse<String>) ResultUtils.error(500, "设置短链状态失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "列出所有短链")
    public BaseResponse<List<ShortUrlInfo>> listAllShortUrls() {
        List<ShortUrlInfo> shortUrls = shortUrlService.listAllShortUrls();
        return ResultUtils.success(shortUrls);
    }
    
    @GetMapping("/object")
    @Operation(summary = "根据对象获取短链")
    public BaseResponse<ShortUrlInfo> getShortUrlByObject(
            @RequestParam String bucketName,
            @RequestParam String objectName) {
        ShortUrlInfo shortUrlInfo = shortUrlService.getShortUrlByObject(bucketName, objectName);
        if (shortUrlInfo == null) {
            return ResultUtils.success(null);  // 返回空表示该对象没有短链
        }
        return ResultUtils.success(shortUrlInfo);
    }
    
    /**
     * 通过短链访问对象 (重定向或直接下载)
     */
    @GetMapping("/{shortCode}")
    @Operation(summary = "访问短链 (下载对象)")
    public ResponseEntity<InputStreamResource> accessShortUrl(@PathVariable String shortCode) {
        try {
            // 获取短链信息
            ShortUrlInfo shortUrlInfo = shortUrlService.getShortUrlInfo(shortCode);
            if (shortUrlInfo == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 增加访问次数
            shortUrlService.incrementVisitCount(shortCode);
            
            // 从 MinIO 下载对象
            InputStream inputStream = objectStorageService.downloadObjectAsStream(
                    shortUrlInfo.getBucketName(), 
                    shortUrlInfo.getObjectName());
            
            InputStreamResource resource = new InputStreamResource(inputStream);
            
            // 提取文件名
            String fileName = shortUrlInfo.getObjectName().contains("/") 
                    ? shortUrlInfo.getObjectName().substring(shortUrlInfo.getObjectName().lastIndexOf("/") + 1) 
                    : shortUrlInfo.getObjectName();
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("通过短链访问对象失败：{}", shortCode, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 预览短链 (在线查看，适用于图片、视频等)
     */
    @GetMapping("/preview/{shortCode}")
    @Operation(summary = "预览短链对象 (在线查看)")
    public ResponseEntity<InputStreamResource> previewShortUrl(@PathVariable String shortCode) {
        try {
            // 获取短链信息
            ShortUrlInfo shortUrlInfo = shortUrlService.getShortUrlInfo(shortCode);
            if (shortUrlInfo == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 增加访问次数
            shortUrlService.incrementVisitCount(shortCode);
            
            // 从 MinIO 下载对象
            InputStream inputStream = objectStorageService.downloadObjectAsStream(
                    shortUrlInfo.getBucketName(), 
                    shortUrlInfo.getObjectName());
            
            InputStreamResource resource = new InputStreamResource(inputStream);
            
            // 尝试根据文件类型设置 Content-Type
            String fileName = shortUrlInfo.getObjectName();
            MediaType mediaType = getMediaTypeFromFileName(fileName);
            
            return ResponseEntity.ok()
                    .contentType(mediaType != null ? mediaType : MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("预览短链对象失败：{}", shortCode, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根据文件名推测媒体类型
     */
    private MediaType getMediaTypeFromFileName(String fileName) {
        if (fileName == null) {
            return null;
        }
        
        String lowerFileName = fileName.toLowerCase();
        if (lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg")) {
            return MediaType.IMAGE_JPEG;
        } else if (lowerFileName.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        } else if (lowerFileName.endsWith(".gif")) {
            return MediaType.IMAGE_GIF;
        } else if (lowerFileName.endsWith(".mp4")) {
            return MediaType.valueOf("video/mp4");
        } else if (lowerFileName.endsWith(".webm")) {
            return MediaType.valueOf("video/webm");
        } else if (lowerFileName.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        } else if (lowerFileName.endsWith(".txt")) {
            return MediaType.TEXT_PLAIN;
        } else if (lowerFileName.endsWith(".html") || lowerFileName.endsWith(".htm")) {
            return MediaType.TEXT_HTML;
        } else if (lowerFileName.endsWith(".json")) {
            return MediaType.APPLICATION_JSON;
        } else if (lowerFileName.endsWith(".xml")) {
            return MediaType.APPLICATION_XML;
        }
        
        return null;
    }
}
