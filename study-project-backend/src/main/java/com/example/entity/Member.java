package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Member {
    private Integer memberId;
    private String username;
    private String password;
    private String phone;
    private String email;
    private LocalDateTime registerTime;
    private String level;
    private Integer points;
    private String avatar; // 头像文件路径
    
    // 构造函数
    public Member() {
        this.registerTime = LocalDateTime.now();
        this.level = "普通会员";
        this.points = 0;
    }
    
    // 从Account转换为Member的构造函数
    public Member(String username, String password, String email) {
        this();
        this.username = username;
        this.password = password;
        this.email = email;
    }
}