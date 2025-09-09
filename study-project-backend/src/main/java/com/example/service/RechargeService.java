package com.example.service;

import com.example.entity.RechargeRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface RechargeService {
    
    /**
     * 创建充值订单
     * @param memberId 会员ID
     * @param amount 充值金额
     * @param paymentMethod 支付方式
     * @return 充值记录，null表示失败
     */
    RechargeRecord createRechargeOrder(Integer memberId, BigDecimal amount, String paymentMethod);
    
    /**
     * 处理充值支付回调
     * @param transactionId 交易流水号
     * @param paymentStatus 支付状态
     * @return 处理结果，null表示成功，非null表示失败原因
     */
    String processPaymentCallback(String transactionId, String paymentStatus);
    
    /**
     * 手动确认充值（管理员操作）
     * @param rechargeId 充值记录ID
     * @return 确认结果，null表示成功，非null表示失败原因
     */
    String confirmRecharge(Integer rechargeId);
    
    /**
     * 退款处理
     * @param rechargeId 充值记录ID
     * @param reason 退款原因
     * @return 退款结果，null表示成功，非null表示失败原因
     */
    String refundRecharge(Integer rechargeId, String reason);
    
    /**
     * 根据ID获取充值记录
     * @param rechargeId 充值记录ID
     * @return 充值记录
     */
    RechargeRecord getRechargeRecordById(Integer rechargeId);
    
    /**
     * 根据交易流水号获取充值记录
     * @param transactionId 交易流水号
     * @return 充值记录
     */
    RechargeRecord getRechargeRecordByTransactionId(String transactionId);
    
    /**
     * 获取会员充值记录
     * @param memberId 会员ID
     * @param page 页码
     * @param size 每页大小
     * @return 充值记录列表
     */
    List<RechargeRecord> getMemberRechargeRecords(Integer memberId, Integer page, Integer size);
    
    /**
     * 获取所有充值记录（管理员）
     * @param page 页码
     * @param size 每页大小
     * @param paymentStatus 支付状态（可选）
     * @return 充值记录列表
     */
    List<RechargeRecord> getAllRechargeRecords(Integer page, Integer size, String paymentStatus);
    
    /**
     * 获取会员充值统计信息
     * @param memberId 会员ID
     * @return 统计信息
     */
    Map<String, Object> getMemberRechargeStatistics(Integer memberId);
    
    /**
     * 获取系统充值统计信息（管理员）
     * @return 统计信息
     */
    Map<String, Object> getSystemRechargeStatistics();
    
    /**
     * 计算充值积分
     * @param amount 充值金额
     * @return 积分数量
     */
    Integer calculateRechargePoints(BigDecimal amount);
    
    /**
     * 获取当前积分兑换比例
     * @return 积分比例（1元=多少积分）
     */
    BigDecimal getCurrentPointsRate();
    
    /**
     * 生成交易流水号
     * @return 交易流水号
     */
    String generateTransactionId();
}