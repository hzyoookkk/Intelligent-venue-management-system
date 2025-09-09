package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberPointsRecord {
    
    private Integer recordId;           // 记录ID
    private Integer memberId;           // 会员ID
    private String changeType;          // 变动类型：earn(获得)、spend(消费)、expire(过期)
    private Integer pointsChange;       // 积分变动数量（正数为增加，负数为减少）
    private Integer pointsBefore;       // 变动前积分
    private Integer pointsAfter;        // 变动后积分
    private String description;         // 变动描述
    private String relatedOrderId;      // 关联订单ID（可选）
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;            // 记录创建时间
    
    // 构造函数
    public MemberPointsRecord(Integer memberId, String changeType, Integer pointsChange, 
                             Integer pointsBefore, Integer pointsAfter, String description) {
        this.memberId = memberId;
        this.changeType = changeType;
        this.pointsChange = pointsChange;
        this.pointsBefore = pointsBefore;
        this.pointsAfter = pointsAfter;
        this.description = description;
        this.createTime = new Date();
    }
}