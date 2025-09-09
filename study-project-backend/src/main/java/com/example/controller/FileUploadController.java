package com.example.controller;

import com.example.entity.RestBean;
import com.example.service.FileUploadService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {
    
    @Resource
    private FileUploadService fileUploadService;
    
    @Value("${spring.servlet.multipart.max-file-size:10MB}")
    private String maxFileSize;
    
    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public ResponseEntity<RestBean<String>> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(RestBean.failure(400, "请选择要上传的文件"));
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest()
                    .body(RestBean.failure(400, "只能上传图片文件"));
            }
            
            // 验证文件大小（从配置文件读取限制）
            long maxSizeBytes = parseSize(maxFileSize);
            if (file.getSize() > maxSizeBytes) {
                return ResponseEntity.badRequest()
                    .body(RestBean.failure(400, "文件大小不能超过" + maxFileSize));
            }
            
            // 获取当前用户
            String username = authentication.getName();
            
            // 上传文件并更新用户头像
            String avatarUrl = fileUploadService.uploadAvatar(file, username);
            
            return ResponseEntity.ok(RestBean.success(avatarUrl));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(RestBean.failure(500, "头像上传失败: " + e.getMessage()));
        }
    }
    
    /**
     * 解析文件大小字符串为字节数
     * @param sizeStr 大小字符串，如"5MB", "2KB"
     * @return 字节数
     */
    private long parseSize(String sizeStr) {
        if (sizeStr == null || sizeStr.trim().isEmpty()) {
            return 5 * 1024 * 1024; // 默认5MB
        }
        
        sizeStr = sizeStr.trim().toUpperCase();
        long multiplier = 1;
        
        if (sizeStr.endsWith("KB")) {
            multiplier = 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        } else if (sizeStr.endsWith("MB")) {
            multiplier = 1024 * 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        } else if (sizeStr.endsWith("GB")) {
            multiplier = 1024 * 1024 * 1024;
            sizeStr = sizeStr.substring(0, sizeStr.length() - 2);
        }
        
        try {
            return Long.parseLong(sizeStr.trim()) * multiplier;
        } catch (NumberFormatException e) {
            return 5 * 1024 * 1024; // 默认5MB
        }
    }
    
    /**
     * 获取头像
     */
    @GetMapping("/avatar/{filename}")
    public ResponseEntity<byte[]> getAvatar(@PathVariable String filename) {
        try {
            return fileUploadService.getAvatar(filename);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 获取课程图片
     */
    @GetMapping("/course-images/{filename}")
    public ResponseEntity<byte[]> getCourseImage(@PathVariable String filename) {
        return fileUploadService.getCourseImageFile(filename);
    }
}