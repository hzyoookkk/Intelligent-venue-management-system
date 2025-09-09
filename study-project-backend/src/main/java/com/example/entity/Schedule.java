package com.example.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * 排课实体类
 * 对应数据表：schedules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Schedule {
    
    /**
     * 排课编号（主键）
     */
    private Long scheduleId;
    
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
    private String instructorName;
    
    /**
     * 排课日期
     */
    private LocalDate scheduleDate;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 上课地点
     */
    private String location;
    
    /**
     * 最大容量
     */
    private Integer capacity;
    
    /**
     * 当前报名人数
     */
    private Integer currentEnrollments;
    
    /**
     * 排课状态（scheduled-已排课，ongoing-进行中，completed-已完成，cancelled-已取消）
     */
    private String status;
    
    /**
     * 取消原因
     */
    private String cancellationReason;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 构造函数 - 创建新排课
     */
    public Schedule(Long courseId, String courseName, String instructorName,
                   LocalDate scheduleDate, LocalTime startTime, LocalTime endTime,
                   String location, Integer capacity) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.instructorName = instructorName;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.location = location;
        this.capacity = capacity;
        this.currentEnrollments = 0;
        this.status = "scheduled";
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
}