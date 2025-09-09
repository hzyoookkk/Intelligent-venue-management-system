package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberLevel {
    
    private Integer levelId;            // 等级ID
    private String levelName;           // 等级名称
    private String levelDescription;    // 等级描述
    private Integer minPoints;          // 升级所需最低积分
    private Integer maxPoints;          // 等级积分上限（可选）
    private Double discountRate;        // 折扣率（0.1表示9折）
    private Integer priorityBooking;    // 提前预约天数
    private Integer freeBookingTimes;   // 每月免费预约次数
    private String specialPrivileges;   // 特殊权益描述
    private String status;              // 状态：active(启用)、inactive(禁用)
    private Integer sortOrder;          // 排序顺序
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;            // 创建时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;            // 更新时间
    
    // 构造函数
    public MemberLevel(String levelName, String levelDescription, Integer minPoints, 
                      Double discountRate, Integer priorityBooking, Integer freeBookingTimes) {
        this.levelName = levelName;
        this.levelDescription = levelDescription;
        this.minPoints = minPoints;
        this.discountRate = discountRate;
        this.priorityBooking = priorityBooking;
        this.freeBookingTimes = freeBookingTimes;
        this.status = "active";
        this.createTime = new Date();
        this.updateTime = new Date();
    }
}