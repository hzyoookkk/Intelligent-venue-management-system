package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 课程评价实体类
 * 对应数据表：reviews
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseReview {
    
    /**
     * 评价编号（主键）
     */
    private Long reviewId;
    
    /**
     * 报名编号（外键）
     */
    private Long enrollmentId;
    
    /**
     * 会员编号（外键）
     */
    private Long memberId;
    
    /**
     * 会员用户名（冗余字段，便于显示）
     */
    private String memberUsername;
    
    /**
     * 课程编号（外键）
     */
    private Long courseId;
    
    /**
     * 课程名称（冗余字段，便于显示）
     */
    private String courseName;
    
    /**
     * 教练姓名（冗余字段，便于显示）
     */
    private String coachName;
    
    /**
     * 评分（1-5分）
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String reviewContent;
    
    /**
     * 评价标签（如：教学认真、内容丰富等）
     */
    private String tags;
    
    /**
     * 是否匿名评价
     */
    private Boolean anonymous;
    
    /**
     * 评价状态（pending-待审核，approved-已通过，rejected-已拒绝）
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 构造函数 - 创建新评价
     */
    public CourseReview(Long enrollmentId, Long memberId, String memberUsername,
                       Long courseId, String courseName, String coachName,
                       Integer rating, String reviewContent) {
        this.enrollmentId = enrollmentId;
        this.memberId = memberId;
        this.memberUsername = memberUsername;
        this.courseId = courseId;
        this.courseName = courseName;
        this.coachName = coachName;
        this.rating = rating;
        this.reviewContent = reviewContent;
        this.anonymous = false;
        this.status = "approved"; // 默认通过，可根据需要修改为需要审核
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}