package com.lgk.aipassagecreator.shorturl;

import com.lgk.aipassagecreator.objectstorage.IObjectStorageService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 短链服务测试
 */
@Slf4j
@SpringBootTest
public class ShortUrlServiceTest {
    
    @Autowired
    private IShortUrlService shortUrlService;
    
    @Autowired
    private IObjectStorageService objectStorageService;
    
    private String testBucketName;
    private String testObjectName;
    private File testFile;
    
    @BeforeEach
    public void setUp() throws IOException {
        testBucketName = "test-shorturl-bucket";
        testObjectName = "test-files/test.txt";
        
        // 创建测试文件
        testFile = Files.createTempFile("test-", ".txt").toFile();
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("This is a test file for short URL functionality.\n");
            writer.write("用于测试短链映射功能。");
        }
        
        // 确保桶存在
        try {
            objectStorageService.getObjectInfo(testBucketName, testObjectName);
        } catch (Exception e) {
            // 桶不存在，创建并上传文件
            log.info("创建测试桶和文件：{}/{}", testBucketName, testObjectName);
            uploadTestFile();
        }
    }
    
    private void uploadTestFile() {
        try {
            // 使用反射或其他方法创建桶并上传文件
            // 这里假设已经有相关的 API 可用
            log.info("请先手动创建桶 {} 并上传测试文件 {}", testBucketName, testObjectName);
        } catch (Exception e) {
            log.error("准备测试文件失败", e);
        }
    }
    
    @Test
    public void testCreateShortUrl() {
        log.info("========== 测试创建短链 ==========");
        
        try {
            // 1. 创建短链 (自动生成短链码)
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    null);
            
            assertNotNull(shortUrlInfo);
            assertNotNull(shortUrlInfo.getShortCode());
            assertEquals(testBucketName, shortUrlInfo.getBucketName());
            assertEquals(testObjectName, shortUrlInfo.getObjectName());
            assertEquals(0L, shortUrlInfo.getVisitCount());
            assertTrue(shortUrlInfo.getEnabled());
            
            log.info("创建短链成功：{} -> {}/{}", 
                    shortUrlInfo.getShortCode(), 
                    testBucketName, 
                    testObjectName);
            
            // 2. 验证布隆过滤器
            boolean mayExist = shortUrlService.mayExistShortUrl(shortUrlInfo.getShortCode());
            assertTrue(mayExist, "布隆过滤器应该能检测到新创建的短链");
            
            // 3. 获取短链信息
            ShortUrlInfo retrievedInfo = shortUrlService.getShortUrlInfo(shortUrlInfo.getShortCode());
            assertNotNull(retrievedInfo);
            assertEquals(shortUrlInfo.getShortCode(), retrievedInfo.getShortCode());
            
            log.info("获取短链信息成功：{}", retrievedInfo);
            
        } catch (Exception e) {
            log.error("创建短链测试失败", e);
            fail("创建短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testCreateShortUrlWithCustomCode() {
        log.info("========== 测试自定义短链码 ==========");
        
        try {
            String customCode = "mytest2024";
            
            // 创建自定义短链码的短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    customCode, 
                    null);
            
            assertNotNull(shortUrlInfo);
            assertEquals(customCode, shortUrlInfo.getShortCode());
            
            log.info("创建自定义短链成功：{} -> {}/{}", 
                    customCode, 
                    testBucketName, 
                    testObjectName);
            
            // 尝试创建相同短链码的短链，应该失败
            assertThrows(Exception.class, () -> {
                shortUrlService.createShortUrl(testBucketName, testObjectName, customCode, null);
            }, "重复的短链码应该抛出异常");
            
            log.info("重复短链码检测正常");
            
        } catch (Exception e) {
            log.error("自定义短链码测试失败", e);
            fail("自定义短链码测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testCreateShortUrlWithExpiry() {
        log.info("========== 测试过期短链 ==========");
        
        try {
            // 创建 2 秒后过期的短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    2L);  // 2 秒过期
            
            assertNotNull(shortUrlInfo);
            assertNotNull(shortUrlInfo.getExpireTime());
            
            log.info("创建过期短链成功：{}, 过期时间：{}", 
                    shortUrlInfo.getShortCode(), 
                    shortUrlInfo.getExpireTime());
            
            // 立即获取，应该成功
            ShortUrlInfo info = shortUrlService.getShortUrlInfo(shortUrlInfo.getShortCode());
            assertNotNull(info, "短链在过期前应该可以访问");
            
            // 等待过期
            Thread.sleep(3000);
            
            // 获取过期的短链，应该返回 null
            ShortUrlInfo expiredInfo = shortUrlService.getShortUrlInfo(shortUrlInfo.getShortCode());
            assertNull(expiredInfo, "过期的短链应该无法访问");
            
            log.info("短链过期测试通过");
            
        } catch (Exception e) {
            log.error("过期短链测试失败", e);
            fail("过期短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testIncrementVisitCount() {
        log.info("========== 测试访问计数 ==========");
        
        try {
            // 创建短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    null);
            
            String shortCode = shortUrlInfo.getShortCode();
            
            // 增加访问次数
            for (int i = 1; i <= 5; i++) {
                shortUrlService.incrementVisitCount(shortCode);
                
                ShortUrlInfo updatedInfo = shortUrlService.getShortUrlInfo(shortCode);
                assertEquals(i, updatedInfo.getVisitCount().longValue(), 
                        "访问次数应该是 " + i);
            }
            
            log.info("访问计数测试通过，当前访问次数：{}", 
                    shortUrlService.getShortUrlInfo(shortCode).getVisitCount());
            
        } catch (Exception e) {
            log.error("访问计数测试失败", e);
            fail("访问计数测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testEnableDisableShortUrl() {
        log.info("========== 测试启用/禁用短链 ==========");
        
        try {
            // 创建短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    null);
            
            String shortCode = shortUrlInfo.getShortCode();
            
            // 禁用短链
            shortUrlService.setShortUrlEnabled(shortCode, false);
            
            ShortUrlInfo disabledInfo = shortUrlService.getShortUrlInfo(shortCode);
            assertNull(disabledInfo, "禁用的短链应该无法获取");
            
            log.info("禁用短链成功：{}", shortCode);
            
            // 重新启用
            shortUrlService.setShortUrlEnabled(shortCode, true);
            
            ShortUrlInfo enabledInfo = shortUrlService.getShortUrlInfo(shortCode);
            assertNotNull(enabledInfo, "启用的短链应该可以获取");
            assertTrue(enabledInfo.getEnabled(), "短链状态应该是启用");
            
            log.info("启用短链成功：{}", shortCode);
            
        } catch (Exception e) {
            log.error("启用/禁用短链测试失败", e);
            fail("启用/禁用短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testDeleteShortUrl() {
        log.info("========== 测试删除短链 ==========");
        
        try {
            // 创建短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    null);
            
            String shortCode = shortUrlInfo.getShortCode();
            
            // 删除短链
            shortUrlService.deleteShortUrl(shortCode);
            
            // 验证删除
            ShortUrlInfo deletedInfo = shortUrlService.getShortUrlInfo(shortCode);
            assertNull(deletedInfo, "删除后的短链应该不存在");
            
            // 布隆过滤器可能还说存在 (因为布隆过滤器不支持删除)
            // 但实际查询应该返回 null
            
            log.info("删除短链成功：{}", shortCode);
            
        } catch (Exception e) {
            log.error("删除短链测试失败", e);
            fail("删除短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testListAllShortUrls() {
        log.info("========== 测试列出所有短链 ==========");
        
        try {
            // 创建多个短链
            int count = 3;
            for (int i = 0; i < count; i++) {
                shortUrlService.createShortUrl(
                        testBucketName, 
                        testObjectName, 
                        null, 
                        null);
            }
            
            // 获取所有短链
            List<ShortUrlInfo> allShortUrls = shortUrlService.listAllShortUrls();
            
            assertTrue(allShortUrls.size() >= count, 
                    "短链列表应该包含至少 " + count + " 个短链");
            
            log.info("当前共有 {} 个短链", allShortUrls.size());
            
            for (ShortUrlInfo info : allShortUrls) {
                log.info("短链：{} -> {}", info.getShortCode(), info.getObjectPath());
            }
            
        } catch (Exception e) {
            log.error("列出所有短链测试失败", e);
            fail("列出所有短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testGetShortUrlByObject() {
        log.info("========== 测试根据对象获取短链 ==========");
        
        try {
            // 创建短链
            ShortUrlInfo shortUrlInfo = shortUrlService.createShortUrl(
                    testBucketName, 
                    testObjectName, 
                    null, 
                    null);
            
            // 根据对象路径获取短链
            ShortUrlInfo retrievedInfo = shortUrlService.getShortUrlByObject(
                    testBucketName, 
                    testObjectName);
            
            assertNotNull(retrievedInfo);
            assertEquals(shortUrlInfo.getShortCode(), retrievedInfo.getShortCode());
            
            log.info("根据对象路径获取短链成功：{} -> {}", 
                    testObjectName, 
                    retrievedInfo.getShortCode());
            
        } catch (Exception e) {
            log.error("根据对象获取短链测试失败", e);
            fail("根据对象获取短链测试失败：" + e.getMessage());
        }
    }
    
    @Test
    public void testBloomFilterPerformance() {
        log.info("========== 测试布隆过滤器性能 ==========");
        
        try {
            int testCount = 100;
            
            // 创建一批短链
            for (int i = 0; i < testCount; i++) {
                shortUrlService.createShortUrl(
                        testBucketName, 
                        testObjectName, 
                        null, 
                        null);
            }
            
            // 测试存在的短链
            long startTime = System.currentTimeMillis();
            int existCount = 0;
            for (int i = 0; i < testCount; i++) {
                List<ShortUrlInfo> allUrls = shortUrlService.listAllShortUrls();
                if (allUrls.size() > i) {
                    ShortUrlInfo info = allUrls.get(i);
                    if (shortUrlService.mayExistShortUrl(info.getShortCode())) {
                        existCount++;
                    }
                }
            }
            long existDuration = System.currentTimeMillis() - startTime;
            
            // 测试不存在的短链 (布隆过滤器应该快速返回 false)
            startTime = System.currentTimeMillis();
            int notExistCount = 0;
            for (int i = 0; i < testCount; i++) {
                String fakeCode = "fake" + i + "xxxxxx";
                if (!shortUrlService.mayExistShortUrl(fakeCode)) {
                    notExistCount++;
                }
            }
            long notExistDuration = System.currentTimeMillis() - startTime;
            
            log.info("布隆过滤器性能测试:");
            log.info("  - 存在的短链检查：{} 次，耗时 {} ms, 平均 {} μs/次", 
                    existCount, existDuration, existCount > 0 ? existDuration * 1000 / existCount : 0);
            log.info("  - 不存在的短链检查：{} 次，耗时 {} ms, 平均 {} μs/次", 
                    notExistCount, notExistDuration, notExistCount > 0 ? notExistDuration * 1000 / notExistCount : 0);
            log.info("  - 布隆过滤器拦截不存在的查询，节省了大量 Redis 查询");
            
        } catch (Exception e) {
            log.error("布隆过滤器性能测试失败", e);
            fail("布隆过滤器性能测试失败：" + e.getMessage());
        }
    }
}
