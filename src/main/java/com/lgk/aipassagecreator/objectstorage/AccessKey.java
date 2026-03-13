package com.lgk.aipassagecreator.objectstorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 访问密钥信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AccessKey {
    
    /**
     * 访问密钥 ID
     */
    private String accessKeyId;
    
    /**
     * 访问密钥 (仅在创建时返回)
     */
    private String accessKeySecret;
    
    /**
     * 状态
     */
    private String status;
    
    /**
     * 创建时间
     */
    private String creationDate;
}
