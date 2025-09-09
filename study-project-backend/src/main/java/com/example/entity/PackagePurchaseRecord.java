package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐购买记录实体类
 */
@Data
public class PackagePurchaseRecord {
    /**
     * 购买记录编号（主键）
     */
    private Integer purchaseRecordId;
    
    /**
     * 套餐编号（外键）
     */
    private Integer packageId;
    
    /**
     * 会员编号（外键）
     */
    private Integer memberId;
    
    /**
     * 购买时间
     */
    private LocalDateTime purchaseTime;
    
    /**
     * 到期时间
     */
    private LocalDateTime expirationTime;
    
    /**
     * 已使用时长（小时）
     */
    private Integer usedDuration;
    
    /**
     * 总时长（小时）
     */
    private Integer totalDuration;
    
    /**
     * 购买价格（实际支付价格，可能享受会员折扣）
     */
    private BigDecimal actualPrice;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 折扣率
     */
    private BigDecimal discountRate;
    
    /**
     * 购买状态（active-有效，expired-已过期，used-已用完）
     */
    private String status;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 订单号
     */
    private String orderNumber;
    
    /**
     * 备注
     */
    private String remarks;
    
    // 关联对象
    /**
     * 套餐信息
     */
    private Package packageInfo;
    
    /**
     * 会员信息
     */
    private Member memberInfo;
    
    // 计算字段
    /**
     * 剩余时长（小时）- 计算字段，不存储在数据库中
     */
    private Integer remainingDuration;
    
    /**
     * 套餐名称 - 关联查询字段
     */
    private String packageName;
    
    /**
     * 套餐描述 - 关联查询字段
     */
    private String packageDescription;
}