package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInRecord {
    
    private Integer recordId;           // 签到记录ID
    private Integer memberId;           // 会员ID
    private Integer pointsEarned;       // 获得积分数
    private Integer consecutiveDays;    // 连续签到天数
    private String checkInType;         // 签到类型：daily(日常签到)、weekly(周签到)、monthly(月签到)
    private Boolean isConsecutive;      // 是否连续签到
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date checkInTime;           // 签到时间
    
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date checkInDate;           // 签到日期（用于判断是否重复签到）
    
    // 构造函数
    public CheckInRecord(Integer memberId, Integer pointsEarned, Integer consecutiveDays, 
                        String checkInType, Boolean isConsecutive) {
        this.memberId = memberId;
        this.pointsEarned = pointsEarned;
        this.consecutiveDays = consecutiveDays;
        this.checkInType = checkInType;
        this.isConsecutive = isConsecutive;
        this.checkInTime = new Date();
        this.checkInDate = new Date();
    }
}