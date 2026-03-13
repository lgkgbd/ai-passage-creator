package com.lgk.aipassagecreator.shorturl;

import cn.hutool.core.util.RandomUtil;
import com.lgk.aipassagecreator.config.ShortUrlProperties;
import com.lgk.aipassagecreator.objectstorage.IObjectStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 布隆过滤器的短链服务实现
 * 
 * 使用 Redis 的 Bloom Filter 来快速判断短链码是否存在:
 * - 布隆过滤器返回 true: 短链可能存在 (需要进一步查询 Redis 确认)
 * - 布隆过滤器返回 false: 短链肯定不存在 (无需查询 Redis，直接返回)
 * 
 * 优点:
 * 1. 高性能：布隆过滤器判断速度远快于直接查询数据库
 * 2. 节省资源：避免大量不存在的短链查询请求打到 Redis/数据库
 * 3. 防恶意攻击：防止恶意遍历短链码的攻击
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BloomFilterShortUrlService implements IShortUrlService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final IObjectStorageService objectStorageService;
    private final ShortUrlProperties shortUrlProperties;
    
    // Redis Key 前缀
    private static final String SHORT_URL_KEY_PREFIX = "short:url:";
    private static final String SHORT_URL_BLOOM_FILTER_KEY = "short:bloomfilter";
    private static final String SHORT_URL_OBJECT_INDEX_KEY_PREFIX = "short:object:index:";
    
    // 短链码长度 (从配置读取)
    private int getShortCodeLength() {
        return shortUrlProperties.getCodeLength();
    }
    
    // 字符集 (从配置读取)
    private String getShortCodeChars() {
        return shortUrlProperties.getAllowedChars();
    }
    
    @Override
    public ShortUrlInfo createShortUrl(String bucketName, String objectName, String customCode, Long expireSeconds) {
        try {
            // 验证对象是否存在
            var objectInfo = objectStorageService.getObjectInfo(bucketName, objectName);
            if (objectInfo == null) {
                throw new IllegalArgumentException("对象不存在：" + bucketName + "/" + objectName);
            }
            
            String shortCode = customCode;
            if (!StringUtils.hasText(shortCode)) {
                // 生成唯一的短链码
                shortCode = generateUniqueShortCode();
            } else {
                // 检查自定义短链码是否已存在
                if (mayExistShortUrl(shortCode)) {
                    ShortUrlInfo existing = getShortUrlInfo(shortCode);
                    if (existing != null) {
                        throw new IllegalArgumentException("短链码已存在：" + shortCode);
                    }
                }
            }
            
            String objectPath = bucketName + "/" + objectName;
            Long currentTime = System.currentTimeMillis();
            Long expireTime = expireSeconds != null ? currentTime + expireSeconds * 1000 : null;
            
            // 创建短链信息
            ShortUrlInfo shortUrlInfo = ShortUrlInfo.builder()
                    .shortCode(shortCode)
                    .objectPath(objectPath)
                    .bucketName(bucketName)
                    .objectName(objectName)
                    .visitCount(0L)
                    .createTime(currentTime)
                    .expireTime(expireTime)
                    .enabled(true)
                    .build();
            
            // 保存到 Redis
            saveShortUrlToRedis(shortUrlInfo);
            
            // 添加到布隆过滤器
            addToBloomFilter(shortCode);
            
            // 建立对象路径到短链的索引 (方便查找某个对象的短链)
            indexObjectToShortCode(bucketName, objectName, shortCode);
            
            log.info("创建短链成功：{} -> {}", shortCode, objectPath);
            return shortUrlInfo;
            
        } catch (Exception e) {
            log.error("创建短链失败：{}/{}, customCode={}", bucketName, objectName, customCode, e);
            throw new RuntimeException("创建短链失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public ShortUrlInfo getShortUrlInfo(String shortCode) {
        if (!StringUtils.hasText(shortCode)) {
            return null;
        }
        
        // 先用布隆过滤器快速判断
        if (!mayExistShortUrl(shortCode)) {
            log.debug("布隆过滤器判断短链不存在：{}", shortCode);
            return null;
        }
        
        // 布隆过滤器说可能存在，从 Redis 查询
        String key = SHORT_URL_KEY_PREFIX + shortCode;
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        ShortUrlInfo shortUrlInfo = (ShortUrlInfo) valueOps.get(key);
        
        if (shortUrlInfo == null) {
            log.debug("Redis 中未找到短链信息：{}", shortCode);
            return null;
        }
        
        // 检查是否禁用
        if (!shortUrlInfo.getEnabled()) {
            log.debug("短链已被禁用：{}", shortCode);
            return null;
        }
        
        // 检查是否过期
        if (shortUrlInfo.getExpireTime() != null && System.currentTimeMillis() > shortUrlInfo.getExpireTime()) {
            log.debug("短链已过期：{}", shortCode);
            // 可以选择删除过期的短链
            deleteShortUrl(shortCode);
            return null;
        }
        
        return shortUrlInfo;
    }
    
    @Override
    public void deleteShortUrl(String shortCode) {
        if (!StringUtils.hasText(shortCode)) {
            return;
        }
        
        try {
            // 获取短链信息以删除索引
            ShortUrlInfo info = getShortUrlInfo(shortCode);
            
            // 从 Redis 删除
            String key = SHORT_URL_KEY_PREFIX + shortCode;
            redisTemplate.delete(key);
            
            // 删除对象索引
            if (info != null) {
                String objectIndexKey = SHORT_URL_OBJECT_INDEX_KEY_PREFIX + info.getObjectPath();
                redisTemplate.delete(objectIndexKey);
            }
            
            // 注意：布隆过滤器不支持删除，所以不调用 removeFromBloomFilter
            
            log.info("删除短链成功：{}", shortCode);
        } catch (Exception e) {
            log.error("删除短链失败：{}", shortCode, e);
            throw new RuntimeException("删除短链失败：" + e.getMessage(), e);
        }
    }
    
    @Override
    public void incrementVisitCount(String shortCode) {
        try {
            String key = SHORT_URL_KEY_PREFIX + shortCode;
            ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
            ShortUrlInfo shortUrlInfo = (ShortUrlInfo) valueOps.get(key);
            
            if (shortUrlInfo != null) {
                shortUrlInfo.setVisitCount(shortUrlInfo.getVisitCount() + 1);
                valueOps.set(key, shortUrlInfo);
                
                // 如果有过期时间，刷新过期时间
                Long ttl = redisTemplate.getExpire(key);
                if (ttl != null && ttl > 0) {
                    redisTemplate.expire(key, ttl, TimeUnit.SECONDS);
                }
            }
        } catch (Exception e) {
            log.error("增加访问次数失败：{}", shortCode, e);
        }
    }
    
    @Override
    public void setShortUrlEnabled(String shortCode, boolean enabled) {
        String key = SHORT_URL_KEY_PREFIX + shortCode;
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        ShortUrlInfo shortUrlInfo = (ShortUrlInfo) valueOps.get(key);
        
        if (shortUrlInfo != null) {
            shortUrlInfo.setEnabled(enabled);
            valueOps.set(key, shortUrlInfo);
            log.info("设置短链状态：{} -> {}", shortCode, enabled ? "启用" : "禁用");
        } else {
            throw new IllegalArgumentException("短链不存在：" + shortCode);
        }
    }
    
    @Override
    public boolean mayExistShortUrl(String shortCode) {
        // 使用 Redis 的 BF.EXISTS 命令检查布隆过滤器
        // 如果 Redis 没有安装 Bloom Filter 模块，可以改用 BitSet 自己实现
        try {
            Object result = redisTemplate.execute(
                    (connection) -> {
                        byte[] key = SHORT_URL_BLOOM_FILTER_KEY.getBytes();
                        byte[] value = shortCode.getBytes();
                        // 尝试使用 Redis Bloom Filter 模块
                        try {
                            return connection.execute("BF.EXISTS", key, value);
                        } catch (Exception e) {
                            // 如果不支持 BF 命令，说明 Redis 没有安装 Bloom Filter 模块
                            // 回退到简单检查 Redis 中是否存在该 key
                            log.warn("Redis 不支持 Bloom Filter，使用备用方案");
                            byte[] fullKey = (SHORT_URL_KEY_PREFIX + shortCode).getBytes();
                            return connection.exists(fullKey) ? 1L : 0L;
                        }
                    },
                    false
            );
            
            // 转换结果：1L 或 Boolean.TRUE 表示存在
            if (result instanceof Long) {
                return ((Long) result) == 1L;
            } else if (result instanceof Boolean) {
                return (Boolean) result;
            }
            return false;
        } catch (Exception e) {
            log.error("检查布隆过滤器失败：{}", shortCode, e);
            // 出错时保守处理，认为可能存在
            return true;
        }
    }
    
    @Override
    public List<ShortUrlInfo> listAllShortUrls() {
        try {
            // 获取所有以 SHORT_URL_KEY_PREFIX 开头的 key
            var keys = redisTemplate.keys(SHORT_URL_KEY_PREFIX + "*");
            List<ShortUrlInfo> shortUrls = new ArrayList<>();
            
            if (keys != null && !keys.isEmpty()) {
                ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
                for (String key : keys) {
                    Object obj = valueOps.get(key);
                    if (obj instanceof ShortUrlInfo) {
                        shortUrls.add((ShortUrlInfo) obj);
                    }
                }
            }
            
            return shortUrls;
        } catch (Exception e) {
            log.error("列出所有短链失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public ShortUrlInfo getShortUrlByObject(String bucketName, String objectName) {
        String objectPath = bucketName + "/" + objectName;
        String objectIndexKey = SHORT_URL_OBJECT_INDEX_KEY_PREFIX + objectPath;
        
        try {
            ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
            Object shortCodeObj = valueOps.get(objectIndexKey);
            
            if (shortCodeObj == null) {
                return null;
            }
            
            String shortCode = shortCodeObj.toString();
            return getShortUrlInfo(shortCode);
        } catch (Exception e) {
            log.error("根据对象路径获取短链失败：{}/{}", bucketName, objectName, e);
            return null;
        }
    }
    
    /**
     * 生成唯一的短链码
     */
    private String generateUniqueShortCode() {
        int maxAttempts = 100;
        int attempt = 0;
        
        while (attempt < maxAttempts) {
            String shortCode = generateRandomCode();
            
            // 检查是否已存在
            if (!mayExistShortUrl(shortCode)) {
                return shortCode;
            }
            
            // 布隆过滤器说可能存在，进一步确认
            ShortUrlInfo existing = getShortUrlInfo(shortCode);
            if (existing == null) {
                return shortCode;
            }
            
            attempt++;
        }
        
        throw new RuntimeException("无法生成唯一的短链码，请重试");
    }
    
    /**
     * 生成随机短链码
     */
    private String generateRandomCode() {
        StringBuilder code = new StringBuilder(getShortCodeLength());
        String chars = getShortCodeChars();
        for (int i = 0; i < getShortCodeLength(); i++) {
            int index = RandomUtil.randomInt(0, chars.length());
            code.append(chars.charAt(index));
        }
        return code.toString();
    }
    
    /**
     * 保存短链信息到 Redis
     */
    private void saveShortUrlToRedis(ShortUrlInfo shortUrlInfo) {
        String key = SHORT_URL_KEY_PREFIX + shortUrlInfo.getShortCode();
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        valueOps.set(key, shortUrlInfo);
        
        // 如果设置了过期时间，添加到 Redis 过期
        if (shortUrlInfo.getExpireTime() != null) {
            long ttlMillis = shortUrlInfo.getExpireTime() - System.currentTimeMillis();
            if (ttlMillis > 0) {
                redisTemplate.expire(key, ttlMillis, TimeUnit.MILLISECONDS);
            }
        }
    }
    
    /**
     * 添加到布隆过滤器
     */
    private void addToBloomFilter(String shortCode) {
        try {
            redisTemplate.execute(
                    (connection) -> {
                        byte[] key = SHORT_URL_BLOOM_FILTER_KEY.getBytes();
                        byte[] value = shortCode.getBytes();
                        // 尝试使用 Redis Bloom Filter 模块
                        try {
                            connection.execute("BF.ADD", key, value);
                        } catch (Exception e) {
                            // 如果不支持 BF 命令，忽略 (使用备用方案)
                            log.debug("Redis 不支持 Bloom Filter ADD 命令");
                        }
                        return null;
                    },
                    false
            );
        } catch (Exception e) {
            log.error("添加到布隆过滤器失败：{}", shortCode, e);
        }
    }
    
    /**
     * 建立对象路径到短链码的索引
     */
    private void indexObjectToShortCode(String bucketName, String objectName, String shortCode) {
        String objectPath = bucketName + "/" + objectName;
        String objectIndexKey = SHORT_URL_OBJECT_INDEX_KEY_PREFIX + objectPath;
        ValueOperations<String, Object> valueOps = redisTemplate.opsForValue();
        valueOps.set(objectIndexKey, shortCode);
    }
}
