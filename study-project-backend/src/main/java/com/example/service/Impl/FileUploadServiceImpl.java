package com.example.service.Impl;

import com.example.entity.Member;
import com.example.mapper.MemberMapper;
import com.example.service.FileUploadService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传服务实现类
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {
    
    @Resource
    private MemberMapper memberMapper;
    
    // 文件上传目录，可以通过配置文件配置
    @Value("${file.upload.path:uploads/avatars}")
    private String uploadPath;
    
    @Override
    public String uploadAvatar(MultipartFile file, String username) throws Exception {
        // 获取用户信息
        Member member = memberMapper.findMemberByNameOrEmail(username);
        if (member == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 创建上传目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = "avatar_" + member.getMemberId() + "_" + UUID.randomUUID().toString() + fileExtension;
        
        // 保存文件
        Path filePath = Paths.get(uploadPath, filename);
        Files.copy(file.getInputStream(), filePath);
        
        // 删除旧头像文件（如果存在）
        if (member.getAvatar() != null && !member.getAvatar().isEmpty()) {
            try {
                // 从URL中提取文件名
                String oldFilename = member.getAvatar();
                if (oldFilename.startsWith("/api/upload/avatar/")) {
                    oldFilename = oldFilename.substring("/api/upload/avatar/".length());
                }
                Path oldFilePath = Paths.get(uploadPath, oldFilename);
                Files.deleteIfExists(oldFilePath);
            } catch (Exception e) {
                // 忽略删除旧文件的错误
            }
        }
        
        // 生成头像访问URL
        String avatarUrl = "/api/upload/avatar/" + filename;
        
        // 更新数据库中的头像路径（存储完整URL）
        member.setAvatar(avatarUrl);
        System.out.println("=== 头像上传调试 ===");
        System.out.println("用户: " + username);
        System.out.println("文件名: " + filename);
        System.out.println("头像URL: " + avatarUrl);
        int updateResult = memberMapper.updateMember(member);
        System.out.println("数据库更新结果: " + updateResult);
        
        // 返回头像访问URL
        return avatarUrl;
    }
    
    @Override
    public ResponseEntity<byte[]> getAvatar(String filename) throws Exception {
        Path filePath = Paths.get(uploadPath, filename);
        
        if (!Files.exists(filePath)) {
            throw new RuntimeException("文件不存在");
        }
        
        byte[] fileContent = Files.readAllBytes(filePath);
        
        // 根据文件扩展名设置Content-Type
        String contentType = Files.probeContentType(filePath);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentLength(fileContent.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(fileContent);
    }
    
    @Override
    public ResponseEntity<byte[]> getCourseImageFile(String filename) {
        try {
            Path filePath = Paths.get(uploadPath, "course-images", filename);
            
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] fileContent = Files.readAllBytes(filePath);
            
            // 根据文件扩展名设置Content-Type
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(contentType));
            headers.setContentLength(fileContent.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}