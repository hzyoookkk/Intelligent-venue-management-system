package com.example.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 */
public interface FileUploadService {
    
    /**
     * 上传头像
     * @param file 头像文件
     * @param username 用户名
     * @return 头像访问URL
     */
    String uploadAvatar(MultipartFile file, String username) throws Exception;
    
    /**
     * 获取头像文件
     * @param filename 文件名
     * @return 文件响应
     */
    ResponseEntity<byte[]> getAvatar(String filename) throws Exception;
    
    /**
     * 获取课程图片文件
     * @param filename 文件名
     * @return 文件响应
     */
    ResponseEntity<byte[]> getCourseImageFile(String filename);
}