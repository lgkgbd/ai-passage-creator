package com.lgk.aipassagecreator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 短链配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "shorturl")
public class ShortUrlProperties {
    
    /**
     * 短链码长度 (默认 6 位)
     */
    private int codeLength = 6;
    
    /**
     * 是否启用布隆过滤器 (默认 true)
     */
    private boolean bloomFilterEnabled = true;
    
    /**
     * 布隆过滤器预期插入元素数量 (默认 100 万)
     */
    private long bloomFilterExpectedInsertions = 1000000L;
    
    /**
     * 布隆过滤器误判率 (默认 0.01%)
     */
    private double bloomFilterFalsePositiveProbability = 0.0001;
    
    /**
     * 短链访问计数过期时间 (秒，默认 24 小时)
     * 超过这个时间没有访问，计数会重置
     */
    private long visitCountExpireSeconds = 86400L;
    
    /**
     * 是否启用访问统计 (默认 true)
     */
    private boolean visitStatisticsEnabled = true;
    
    /**
     * 最大短链数量限制 (默认 -1 表示不限制)
     */
    private long maxShortUrls = -1L;
    
    /**
     * 允许的自定义短链码字符集
     * 去除易混淆字符：0/O, 1/l/I
     */
    private String allowedChars = "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
}
