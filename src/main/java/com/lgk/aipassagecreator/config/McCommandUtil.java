package com.lgk.aipassagecreator.config;

import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * MinIO Client (mc) 命令行工具类
 * 
 * 提供执行 mc 命令的通用方法
 */
@Slf4j
public class McCommandUtil {
    
    /**
     * MinIO 别名名称
     */
    public static final String MINIO_ALIAS = "myminio";
    
    /**
     * mc 命令
     */
    public static final String MC_COMMAND = "mc";
    
    /**
     * 命令执行超时时间 (秒)
     */
    private static final int TIMEOUT_SECONDS = 30;
    
    /**
     * 执行命令并返回退出码
     * 
     * @param command 命令数组
     * @return 退出码 (0 表示成功)
     * @throws IOException IO 异常
     * @throws InterruptedException 中断异常
     */
    public static int executeCommand(String[] command) throws IOException, InterruptedException {
        return executeCommand(command, false);
    }
    
    /**
     * 执行命令并返回退出码
     * 
     * @param command 命令数组
     * @param logOutput 是否记录输出日志
     * @return 退出码 (0 表示成功)
     * @throws IOException IO 异常
     * @throws InterruptedException 中断异常
     */
    public static int executeCommand(String[] command, boolean logOutput) throws IOException, InterruptedException {
        log.debug("执行命令：{}", String.join(" ", command));
        
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        
        // 读取输出
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (logOutput) {
                    log.debug("命令输出：{}", line);
                }
            }
        }
        
        // 等待命令完成，设置超时
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!completed) {
            process.destroy();
            throw new RuntimeException("命令执行超时 (" + TIMEOUT_SECONDS + "秒)");
        }
        
        int exitCode = process.exitValue();
        log.debug("命令退出码：{}", exitCode);
        
        return exitCode;
    }
    
    /**
     * 执行命令并返回输出
     * 
     * @param command 命令数组
     * @return 命令输出
     * @throws IOException IO 异常
     * @throws InterruptedException 中断异常
     */
    public static String executeCommandWithOutput(String[] command) throws IOException, InterruptedException {
        return executeCommandWithOutput(command, false);
    }
    
    /**
     * 执行命令并返回输出
     * 
     * @param command 命令数组
     * @param logOutput 是否记录输出日志
     * @return 命令输出
     * @throws IOException IO 异常
     * @throws InterruptedException 中断异常
     */
    public static String executeCommandWithOutput(String[] command, boolean logOutput) throws IOException, InterruptedException {
        log.debug("执行命令：{}", String.join(" ", command));
        
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        
        // 读取输出
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                if (logOutput) {
                    log.debug("命令输出：{}", line);
                }
            }
        }
        
        // 等待命令完成
        boolean completed = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!completed) {
            process.destroy();
            throw new RuntimeException("命令执行超时 (" + TIMEOUT_SECONDS + "秒)");
        }
        
        int exitCode = process.exitValue();
        if (exitCode != 0) {
            throw new RuntimeException("命令执行失败，退出码：" + exitCode + "\n输出：" + output);
        }
        
        log.debug("命令输出：\n{}", output);
        
        return output.toString();
    }
    
    /**
     * 检查 mc 是否已安装
     * 
     * @return true 表示已安装
     */
    public static boolean isMcInstalled() {
        try {
            String[] command = {MC_COMMAND, "--version"};
            int exitCode = executeCommand(command, false);
            return exitCode == 0;
        } catch (Exception e) {
            log.debug("mc 命令检查失败：{}", e.getMessage());
            return false;
        }
    }
}
