package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;

import java.time.LocalDateTime;

/**
 * 课程报名实体类
 * 对应数据表：course_enrollments
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseEnrollment {
    
    /**
     * 报名编号（主键）
     */
    private Long enrollmentId;
    
    /**
     * 排课编号（外键）
     */
    private Long scheduleId;
    
    /**
     * 会员编号（外键）
     */
    private Long memberId;
    
    /**
     * 会员用户名（冗余字段，便于显示）
     */
    private String memberUsername;
    
    /**
     * 课程名称（冗余字段，便于显示）
     */
    private String courseName;
    
    /**
     * 教练姓名（冗余字段，便于显示）
     */
    private String instructorName;
    
    /**
     * 报名状态（enrolled-已报名，checked_in-已签到，completed-已完成，cancelled-已取消）
     */
    private String enrollmentStatus;
    
    /**
     * 报名时间
     */
    private LocalDateTime enrollmentTime;
    
    /**
     * 签到时间
     */
    private LocalDateTime checkinTime;
    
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
     * 备注
     */
    private String notes;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 排课日期（来自schedules表的schedule_date字段）
     */
    private String date;
    
    /**
     * 开始时间（来自schedules表的start_time字段）
     */
    private String startTime;
    
    /**
     * 结束时间（来自schedules表的end_time字段）
     */
    private String endTime;
    
    /**
     * 课程类型（来自courses表的course_type字段）
     */
    private String courseType;
    
    /**
     * 构造函数 - 创建新报名
     */
    public CourseEnrollment(Long scheduleId, Long memberId, String memberUsername,
                           String courseName, String instructorName) {
        this.scheduleId = scheduleId;
        this.memberId = memberId;
        this.memberUsername = memberUsername;
        this.courseName = courseName;
        this.instructorName = instructorName;
        this.enrollmentStatus = "enrolled";
        this.enrollmentTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}