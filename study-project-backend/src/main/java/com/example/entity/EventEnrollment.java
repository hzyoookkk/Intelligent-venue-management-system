package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 活动报名实体类
 * 对应数据表：eventEnrollments
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventEnrollment {
    
    /**
     * 报名编号（主键）
     */
    private Long enrollmentId;
    
    /**
     * 活动编号（外键）
     */
    private Long eventId;
    
    /**
     * 会员编号（外键）
     */
    private Long memberId;
    
    /**
     * 报名状态（enrolled-已报名，checkedIn-已签到，completed-已完成，cancelled-已取消）
     */
    private String status;
    
    /**
     * 报名时间
     */
    private LocalDateTime enrollmentTime;
    
    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;
    
    /**
     * 完成时间
     */
    private LocalDateTime completionTime;
    
    /**
     * 取消时间
     */
    private LocalDateTime cancellationTime;
    
    /**
     * 取消原因
     */
    private String cancellationReason;
    
    /**
     * 审核状态（pending-待审核，approved-已通过，rejected-已拒绝）
     */
    private String approvalStatus;
    
    /**
     * 审核时间
     */
    private LocalDateTime approvalTime;
    
    /**
     * 审核备注
     */
    private String approvalRemarks;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 获得积分数
     */
    private Integer pointsEarned;
    
    /**
     * 签到时间（Activity模块兼容字段）
     */
    private LocalDateTime attendanceTime;
    
    /**
     * 活动评分（1-5分）
     */
    private Integer rating;
    
    /**
     * 参与反馈
     */
    private String feedback;
    
    // 以下字段用于JOIN查询events表时获取活动信息
    /**
     * 活动名称（JOIN查询字段）
     */
    private String eventName;
    
    /**
     * 活动描述（JOIN查询字段）
     */
    private String eventDescription;
    
    /**
     * 活动地点（JOIN查询字段）
     */
    private String eventLocation;
    
    /**
     * 活动开始时间（JOIN查询字段）
     */
    private LocalDateTime eventStartTime;
    
    /**
     * 活动结束时间（JOIN查询字段）
     */
    private LocalDateTime eventEndTime;
    
    /**
     * 活动费用（JOIN查询字段）
     */
    private java.math.BigDecimal eventFee;
    
    /**
     * 活动类型（JOIN查询字段）
     */
    private String eventType;
    
    /**
     * 构造函数 - 会员报名活动
     */
    public EventEnrollment(Long eventId, Long memberId) {
        this.eventId = eventId;
        this.memberId = memberId;
        this.status = "enrolled";
        this.approvalStatus = "approved"; // 默认自动通过，如果需要审核则设为pending
        this.enrollmentTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        this.pointsEarned = 0; // 默认积分为0
        this.rating = null; // 默认评分为空
        this.feedback = null; // 默认反馈为空
    }
    
    /**
     * 构造函数 - 需要审核的报名（已移除审核功能，直接通过）
     */
    public EventEnrollment(Long eventId, Long memberId, boolean requiresApproval) {
        this.eventId = eventId;
        this.memberId = memberId;
        this.status = "enrolled";
        this.approvalStatus = "approved"; // 直接通过，不再需要审核
        this.enrollmentTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
        this.pointsEarned = 0; // 默认积分为0
        this.rating = null; // 默认评分为空
        this.feedback = null; // 默认反馈为空
    }
}