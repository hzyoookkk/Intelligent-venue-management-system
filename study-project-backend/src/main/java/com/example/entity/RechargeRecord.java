package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RechargeRecord {
    
    private Integer rechargeId;         // 充值记录ID
    private Integer memberId;           // 会员ID
    private BigDecimal amount;          // 充值金额
    private Integer pointsEarned;       // 获得积分数
    private BigDecimal pointsRate;      // 积分比例（1元=多少积分）
    private String paymentMethod;       // 支付方式：alipay(支付宝)、wechat(微信)、bank_card(银行卡)、cash(现金)
    private String paymentStatus;       // 支付状态：pending(待支付)、paid(已支付)、failed(支付失败)、refunded(已退款)
    private String transactionId;       // 交易流水号
    private String description;         // 充值描述
    private String remark;              // 备注信息
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date rechargeTime;          // 充值时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date paymentTime;           // 支付完成时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;            // 记录创建时间
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;            // 记录更新时间
    
    // 构造函数
    public RechargeRecord(Integer memberId, BigDecimal amount, Integer pointsEarned, 
                         BigDecimal pointsRate, String paymentMethod, String transactionId) {
        this.memberId = memberId;
        this.amount = amount;
        this.pointsEarned = pointsEarned;
        this.pointsRate = pointsRate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "pending";
        this.transactionId = transactionId;
        this.description = "会员充值";
        this.rechargeTime = new Date();
        this.createTime = new Date();
        this.updateTime = new Date();
    }
    
    // 构造函数 - 简化版本
    public RechargeRecord(Integer memberId, BigDecimal amount, String paymentMethod) {
        this.memberId = memberId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "pending";
        this.pointsRate = new BigDecimal("10"); // 默认1元=10积分
        this.pointsEarned = amount.multiply(pointsRate).intValue();
        this.description = "会员充值";
        this.rechargeTime = new Date();
        this.createTime = new Date();
        this.updateTime = new Date();
    }
}