package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 活动评价实体类
 * 对应数据表：eventReviews
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventReview {
    
    /**
     * 评价编号（主键）
     */
    private Long reviewId;
    
    /**
     * 报名编号（外键）
     */
    private Long enrollmentId;
    
    /**
     * 活动编号（外键，冗余字段便于查询）
     */
    private Long eventId;
    
    /**
     * 会员编号（外键，冗余字段便于查询）
     */
    private Long memberId;
    
    /**
     * 评分（1-5分）
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String reviewContent;
    
    /**
     * 评价时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 是否匿名评价
     */
    private Boolean isAnonymous;
    
    /**
     * 评价状态（published-已发布，hidden-已隐藏，deleted-已删除）
     */
    private String status;
    
    /**
     * 管理员回复
     */
    private String adminReply;
    
    /**
     * 管理员回复时间
     */
    private LocalDateTime adminReplyTime;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 构造函数 - 创建评价
     */
    public EventReview(Long enrollmentId, Long eventId, Long memberId, Integer rating, String reviewContent) {
        this.enrollmentId = enrollmentId;
        this.eventId = eventId;
        this.memberId = memberId;
        this.rating = rating;
        this.reviewContent = reviewContent;
        this.isAnonymous = false;
        this.status = "published";
        this.likeCount = 0;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    /**
     * 构造函数 - 创建匿名评价
     */
    public EventReview(Long enrollmentId, Long eventId, Long memberId, Integer rating, 
                      String reviewContent, Boolean isAnonymous) {
        this.enrollmentId = enrollmentId;
        this.eventId = eventId;
        this.memberId = memberId;
        this.rating = rating;
        this.reviewContent = reviewContent;
        this.isAnonymous = isAnonymous;
        this.status = "published";
        this.likeCount = 0;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}