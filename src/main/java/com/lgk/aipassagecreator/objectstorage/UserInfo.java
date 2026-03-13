package com.lgk.aipassagecreator.objectstorage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo {
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 用户 ID
     */
    private String userId;
    
    /**
     * ARN(Amazon Resource Name)
     */
    private String arn;
    
    /**
     * 创建时间
     */
    private String creationDate;
    
    /**
     * 状态
     */
    private String status;
}
