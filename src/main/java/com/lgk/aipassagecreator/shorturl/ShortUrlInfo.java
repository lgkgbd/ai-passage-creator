package com.lgk.aipassagecreator.shorturl;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 短链信息实体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShortUrlInfo {
    
    /**
     * 短链码 (唯一标识)
     */
    private String shortCode;
    
    /**
     * 原始对象路径 (bucketName/objectName)
     */
    private String objectPath;
    
    /**
     * 桶名称
     */
    private String bucketName;
    
    /**
     * 对象名称
     */
    private String objectName;
    
    /**
     * 访问次数
     */
    private Long visitCount;
    
    /**
     * 创建时间戳
     */
    private Long createTime;
    
    /**
     * 过期时间戳 (可选，为 null 表示永不过期)
     */
    private Long expireTime;
    
    /**
     * 是否启用
     */
    private Boolean enabled;
}
