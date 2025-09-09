package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 课程实体类
 * 对应数据表：courses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    
    /**
     * 课程编号（主键）
     */
    private Long courseId;
    
    /**
     * 课程名称
     */
    private String name;
    
    /**
     * 课程描述
     */
    private String description;
    
    /**
     * 教练ID（外键关联教练表）
     */
    private Long coachId;
    
    /**
     * 教练姓名（冗余字段，便于显示）
     */
    private String coachName;
    
    /**
     * 上课地点
     */
    private String location;
    
    /**
     * 可容纳人数
     */
    private Integer capacity;
    
    /**
     * 课程价格
     */
    private BigDecimal price;
    
    /**
     * 课程类型（羽毛球、篮球、乒乓球等）
     */
    private String courseType;
    
    /**
     * 课程难度（初级、中级、高级）
     */
    private String difficulty;
    
    /**
     * 课程时长（分钟）
     */
    private Integer duration;
    
    /**
     * 课程状态（active-活跃，inactive-停用）
     */
    private String status;
    
    /**
     * 课程图片URL
     */
    private String imageUrl;
    
    /**
     * 课程要求
     */
    private String requirements;
    
    /**
     * 积分奖励
     */
    private Integer pointsReward;
    
    /**
     * 创建者ID
     */
    private Long creatorId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 构造函数 - 创建新课程
     */
    public Course(String name, String description, Long coachId, String coachName,
                 String location, Integer capacity, BigDecimal price, String courseType) {
        this.name = name;
        this.description = description;
        this.coachId = coachId;
        this.coachName = coachName;
        this.location = location;
        this.capacity = capacity;
        this.price = price;
        this.courseType = courseType;
        this.difficulty = "初级";
        this.duration = 60; // 默认60分钟
        this.status = "active";
        this.pointsReward = 10; // 默认10积分
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}