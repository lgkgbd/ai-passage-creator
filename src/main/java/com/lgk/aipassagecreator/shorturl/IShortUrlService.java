package com.lgk.aipassagecreator.shorturl;

import java.util.List;

/**
 * 短链服务接口
 */
public interface IShortUrlService {
    
    /**
     * 为 MinIO 对象创建短链
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @param customCode 自定义短链码 (可选，null 表示自动生成)
     * @param expireSeconds 过期时间 (秒，null 表示永不过期)
     * @return 短链信息
     */
    ShortUrlInfo createShortUrl(String bucketName, String objectName, String customCode, Long expireSeconds);
    
    /**
     * 获取短链信息
     * @param shortCode 短链码
     * @return 短链信息，不存在返回 null
     */
    ShortUrlInfo getShortUrlInfo(String shortCode);
    
    /**
     * 删除短链
     * @param shortCode 短链码
     */
    void deleteShortUrl(String shortCode);
    
    /**
     * 更新短链访问次数
     * @param shortCode 短链码
     */
    void incrementVisitCount(String shortCode);
    
    /**
     * 启用/禁用短链
     * @param shortCode 短链码
     * @param enabled 是否启用
     */
    void setShortUrlEnabled(String shortCode, boolean enabled);
    
    /**
     * 检查短链码是否存在 (使用布隆过滤器)
     * @param shortCode 短链码
     * @return true-可能存在，false-肯定不存在
     */
    boolean mayExistShortUrl(String shortCode);
    
    /**
     * 列出所有短链
     * @return 短链列表
     */
    List<ShortUrlInfo> listAllShortUrls();
    
    /**
     * 根据对象路径获取短链 (如果存在)
     * @param bucketName 桶名称
     * @param objectName 对象名称
     * @return 短链信息，不存在返回 null
     */
    ShortUrlInfo getShortUrlByObject(String bucketName, String objectName);
}
