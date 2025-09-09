package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员权益实体类
 */
@Data
public class MemberBenefit {
    private Integer benefitId;
    private String benefitName;
    private String description;
    private String benefitType; // 积分规则、优惠折扣、专属活动等
    private String targetLevel; // 适用的会员等级
    private String benefitValue; // 权益值（如折扣比例、积分倍数等）
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status; // active、inactive
    private LocalDateTime createTime;
    
    public MemberBenefit() {
        this.createTime = LocalDateTime.now();
        this.status = "active";
    }
}