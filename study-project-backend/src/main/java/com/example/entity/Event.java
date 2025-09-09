package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动实体类
 * 对应数据表：events
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Event {
    
    /**
     * 活动编号（主键）
     */
    private Long eventId;
    
    /**
     * 活动名称
     */
    private String name;
    
    /**
     * 活动描述
     */
    private String description;
    
    /**
     * 活动地点
     */
    private String location;
    
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    /**
     * 活动容量
     */
    private Integer capacity;
    
    /**
     * 活动费用
     */
    private BigDecimal fee;
    
    /**
     * 活动状态（draft-草稿，published-已发布，ongoing-进行中，completed-已完成，cancelled-已取消）
     */
    private String status;
    
    /**
     * 活动类型（competition-竞赛，training-培训，lecture-讲座，social-社交）
     */
    private String eventType;
    
    /**
     * 报名截止时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime registrationDeadline;
    
    /**
     * 活动要求
     */
    private String requirements;
    
    /**
     * 联系方式
     */
    private String contactInfo;
    
    /**
     * 活动图片URL
     */
    private String imageUrl;
    
    /**
     * 活动标签
     */
    private String tags;
    
    /**
     * 取消原因
     */
    private String cancellationReason;
    
    /**
     * 积分奖励
     */
    private Integer pointsReward;
    
    /**
     * 组织者ID
     */
    private Long organizerId;
    
    /**
     * 最大参与人数
     */
    private Integer maxParticipants;
    
    /**
     * 当前报名人数
     */
    private Integer currentEnrollments;
    
    /**
     * 创建者ID
     */
    private Long creatorId;
    
    /**
     * 是否需要审核
     */
    private Boolean requiresApproval;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    /**
     * 构造函数 - 创建新活动
     */
    public Event(String name, String description, String location, 
                LocalDateTime startTime, LocalDateTime endTime, 
                Integer capacity, BigDecimal fee, String eventType) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.capacity = capacity;
        this.fee = fee;
        this.eventType = eventType;
        this.status = "draft";
        this.pointsReward = 0;
        this.currentEnrollments = 0;
        this.requiresApproval = false; // 默认不需要审核
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}