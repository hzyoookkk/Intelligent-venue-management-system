package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActivityParticipation {
    
    private Integer participationId;    // 参与记录ID
    private Integer activityId;         // 活动ID
    private Integer memberId;           // 会员ID
    private String participationStatus; // 参与状态：registered(已报名)、attended(已参加)、absent(缺席)、cancelled(已取消)
    private Integer pointsEarned;       // 获得积分数
    private String feedback;            // 参与反馈
    private Integer rating;             // 活动评分（1-5分）
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date registrationTime;      // 报名时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date attendanceTime;        // 签到时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;            // 记录创建时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;            // 记录更新时间
    
    // 构造函数 - 报名时使用
    public ActivityParticipation(Integer activityId, Integer memberId) {
        this.activityId = activityId;
        this.memberId = memberId;
        this.participationStatus = "registered";
        this.pointsEarned = 0;
        this.registrationTime = new Date();
        this.createTime = new Date();
        this.updateTime = new Date();
    }
    
    // 构造函数 - 签到时使用
    public ActivityParticipation(Integer activityId, Integer memberId, Integer pointsEarned) {
        this.activityId = activityId;
        this.memberId = memberId;
        this.participationStatus = "attended";
        this.pointsEarned = pointsEarned;
        this.attendanceTime = new Date();
        this.createTime = new Date();
        this.updateTime = new Date();
    }
}