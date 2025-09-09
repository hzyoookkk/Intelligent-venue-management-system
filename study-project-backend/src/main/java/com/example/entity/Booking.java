package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预约实体类
 */
@Data
public class Booking {
    /**
     * 预约编号
     */
    private Integer bookingId;
    
    /**
     * 场地编号
     */
    private Integer courtId;
    
    /**
     * 会员编号
     */
    private Integer memberId;
    
    /**
     * 预约开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 预约结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    // bookingDate 和 durationHours 字段已移除，因为数据库表结构中没有这些字段
    
    /**
     * 预计使用人数
     */
    private Integer estimatedPeople;
    
    /**
     * 预约状态（upcoming-即将开始、ongoing-进行中、completed-已完成、cancelled-已取消）
     */
    private String status;
    
    /**
     * 预约总费用
     */
    private BigDecimal totalAmount;
    
    /**
     * 支付状态（unpaid-未支付、paid-已支付、refunded-已退款）
     */
    private String paymentStatus;
    
    /**
     * 预约时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime bookingTime;
    
    /**
     * 备注
     */
    private String remarks;
    
    /**
     * 取消时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancelTime;
    
    /**
     * 取消原因
     */
    private String cancelReason;
    
    // 关联信息（用于查询时返回）
    /**
     * 场地名称
     */
    private String courtName;
    
    /**
     * 场地类型
     */
    private String courtType;
    
    /**
     * 会员用户名
     */
    private String memberUsername;
}