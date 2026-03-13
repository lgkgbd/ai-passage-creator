package com.lgk.aipassagecreator.objectstorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对象信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ObjectInfo {
    
    /**
     * 对象名称
     */
    private String objectName;
    
    /**
     * 对象大小
     */
    private Long size;
    
    /**
     * 内容类型
     */
    private String contentType;
    
    /**
     * 创建时间
     */
    private String creationTime;
    
    /**
     * 最后修改时间
     */
    private String lastModifiedTime;
    
    /**
     * ETag
     */
    private String etag;
}