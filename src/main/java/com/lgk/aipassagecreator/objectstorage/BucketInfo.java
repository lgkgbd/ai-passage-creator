package com.lgk.aipassagecreator.objectstorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 桶信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BucketInfo {
    
    /**
     * 桶名称
     */
    private String bucketName;
    
    /**
     * 创建时间
     */
    private String creationDate;
    
    /**
     * 位置
     */
    private String location;
}
