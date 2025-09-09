package com.example.service.Impl;

import com.example.entity.Member;
import com.example.entity.RechargeRecord;
import com.example.mapper.MemberMapper;
import com.example.mapper.RechargeRecordMapper;
import com.example.service.MemberService;
import com.example.service.RechargeService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RechargeServiceImpl implements RechargeService {
    
    @Resource
    private RechargeRecordMapper rechargeRecordMapper;
    
    @Resource
    private MemberMapper memberMapper;
    
    @Resource
    private MemberService memberService;
    
    // 默认积分兑换比例：1元 = 10积分
    private static final BigDecimal DEFAULT_POINTS_RATE = new BigDecimal("10");
    
    @Override
    @Transactional
    public RechargeRecord createRechargeOrder(Integer memberId, BigDecimal amount, String paymentMethod) {
        if (memberId == null || amount == null || paymentMethod == null) {
            return null;
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        
        // 检查会员是否存在
        Member member = memberMapper.findMemberById(memberId);
        if (member == null) {
            return null;
        }
        
        try {
            // 生成交易流水号
            String transactionId = generateTransactionId();
            
            // 计算积分
            Integer pointsEarned = calculateRechargePoints(amount);
            
            // 创建充值记录
            RechargeRecord record = new RechargeRecord(
                memberId, amount, pointsEarned, DEFAULT_POINTS_RATE, paymentMethod, transactionId
            );
            
            int result = rechargeRecordMapper.insertRechargeRecord(record);
            if (result > 0) {
                return record;
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    @Transactional
    public String processPaymentCallback(String transactionId, String paymentStatus) {
        if (transactionId == null || paymentStatus == null) {
            return "参数不能为空";
        }
        
        // 查找充值记录
        RechargeRecord record = rechargeRecordMapper.findByTransactionId(transactionId);
        if (record == null) {
            return "充值记录不存在";
        }
        
        if ("paid".equals(record.getPaymentStatus())) {
            return "该订单已处理";
        }
        
        try {
            Date now = new Date();
            
            if ("paid".equals(paymentStatus)) {
                // 支付成功，更新状态并增加积分
                int updateResult = rechargeRecordMapper.updatePaymentStatus(
                    record.getRechargeId(), "paid", now, now);
                if (updateResult <= 0) {
                    return "更新支付状态失败";
                }
                
                // 增加会员积分
                String pointsResult = memberService.addMemberPoints(
                    record.getMemberId(),
                    record.getPointsEarned(),
                    "充值获得积分，金额：" + record.getAmount() + "元",
                    transactionId
                );
                
                if (pointsResult != null) {
                    throw new RuntimeException("积分增加失败：" + pointsResult);
                }
                
                return null; // 处理成功
            } else if ("failed".equals(paymentStatus)) {
                // 支付失败
                int updateResult = rechargeRecordMapper.updatePaymentStatus(
                    record.getRechargeId(), "failed", null, now);
                if (updateResult > 0) {
                    return null; // 处理成功
                } else {
                    return "更新支付状态失败";
                }
            } else {
                return "不支持的支付状态：" + paymentStatus;
            }
        } catch (Exception e) {
            return "处理支付回调失败：" + e.getMessage();
        }
    }
    
    @Override
    @Transactional
    public String confirmRecharge(Integer rechargeId) {
        if (rechargeId == null) {
            return "充值记录ID不能为空";
        }
        
        RechargeRecord record = rechargeRecordMapper.findById(rechargeId);
        if (record == null) {
            return "充值记录不存在";
        }
        
        if ("paid".equals(record.getPaymentStatus())) {
            return "该充值已确认";
        }
        
        if (!"pending".equals(record.getPaymentStatus())) {
            return "只能确认待支付状态的充值";
        }
        
        try {
            Date now = new Date();
            
            // 更新支付状态
            int updateResult = rechargeRecordMapper.updatePaymentStatus(
                rechargeId, "paid", now, now);
            if (updateResult <= 0) {
                return "更新支付状态失败";
            }
            
            // 增加会员积分
            String pointsResult = memberService.addMemberPoints(
                record.getMemberId(),
                record.getPointsEarned(),
                "管理员确认充值，金额：" + record.getAmount() + "元",
                record.getTransactionId()
            );
            
            if (pointsResult != null) {
                throw new RuntimeException("积分增加失败：" + pointsResult);
            }
            
            return null; // 确认成功
        } catch (Exception e) {
            return "确认充值失败：" + e.getMessage();
        }
    }
    
    @Override
    @Transactional
    public String refundRecharge(Integer rechargeId, String reason) {
        if (rechargeId == null) {
            return "充值记录ID不能为空";
        }
        
        RechargeRecord record = rechargeRecordMapper.findById(rechargeId);
        if (record == null) {
            return "充值记录不存在";
        }
        
        if (!"paid".equals(record.getPaymentStatus())) {
            return "只能退款已支付的充值";
        }
        
        try {
            Date now = new Date();
            
            // 更新支付状态为已退款
            int updateResult = rechargeRecordMapper.updatePaymentStatus(
                rechargeId, "refunded", record.getPaymentTime(), now);
            if (updateResult <= 0) {
                return "更新退款状态失败";
            }
            
            // 扣除会员积分
            String pointsResult = memberService.deductMemberPoints(
                record.getMemberId(),
                record.getPointsEarned(),
                "充值退款扣除积分，原因：" + (reason != null ? reason : "管理员操作"),
                record.getTransactionId()
            );
            
            if (pointsResult != null) {
                // 如果积分扣除失败，记录日志但不回滚退款状态
                System.err.println("退款时积分扣除失败：" + pointsResult);
            }
            
            return null; // 退款成功
        } catch (Exception e) {
            return "退款处理失败：" + e.getMessage();
        }
    }
    
    @Override
    public RechargeRecord getRechargeRecordById(Integer rechargeId) {
        if (rechargeId == null) {
            return null;
        }
        return rechargeRecordMapper.findById(rechargeId);
    }
    
    @Override
    public RechargeRecord getRechargeRecordByTransactionId(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            return null;
        }
        return rechargeRecordMapper.findByTransactionId(transactionId);
    }
    
    @Override
    public List<RechargeRecord> getMemberRechargeRecords(Integer memberId, Integer page, Integer size) {
        if (memberId == null) {
            return null;
        }
        
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        if (size > 100) size = 100; // 限制最大页面大小
        
        int offset = (page - 1) * size;
        return rechargeRecordMapper.findByMemberId(memberId, offset, size);
    }
    
    @Override
    public List<RechargeRecord> getAllRechargeRecords(Integer page, Integer size, String paymentStatus) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        if (size > 100) size = 100;
        
        int offset = (page - 1) * size;
        
        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            return rechargeRecordMapper.findByPaymentStatus(paymentStatus, offset, size);
        } else {
            return rechargeRecordMapper.findAllRecords(offset, size);
        }
    }
    
    @Override
    public Map<String, Object> getMemberRechargeStatistics(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 充值总金额
            BigDecimal totalAmount = rechargeRecordMapper.getTotalAmountByMemberId(memberId);
            statistics.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);
            
            // 充值获得的总积分
            Integer totalPoints = rechargeRecordMapper.getTotalPointsByMemberId(memberId);
            statistics.put("totalPointsFromRecharge", totalPoints != null ? totalPoints : 0);
            
            // 充值次数
            Integer rechargeCount = rechargeRecordMapper.countByMemberId(memberId);
            statistics.put("rechargeCount", rechargeCount != null ? rechargeCount : 0);
            
            // 平均充值金额
            if (rechargeCount != null && rechargeCount > 0 && totalAmount != null) {
                BigDecimal averageAmount = totalAmount.divide(new BigDecimal(rechargeCount), 2, BigDecimal.ROUND_HALF_UP);
                statistics.put("averageAmount", averageAmount);
            } else {
                statistics.put("averageAmount", BigDecimal.ZERO);
            }
            
            return statistics;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getSystemRechargeStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 今日充值总金额
            BigDecimal todayAmount = rechargeRecordMapper.getTodayTotalAmount();
            statistics.put("todayAmount", todayAmount != null ? todayAmount : BigDecimal.ZERO);
            
            // 本月充值总金额
            BigDecimal thisMonthAmount = rechargeRecordMapper.getThisMonthTotalAmount();
            statistics.put("thisMonthAmount", thisMonthAmount != null ? thisMonthAmount : BigDecimal.ZERO);
            
            // 总充值记录数
            Integer totalRecords = rechargeRecordMapper.countAllRecords();
            statistics.put("totalRecords", totalRecords != null ? totalRecords : 0);
            
            // 待处理充值数
            Integer pendingRecords = rechargeRecordMapper.countByPaymentStatus("pending");
            statistics.put("pendingRecords", pendingRecords != null ? pendingRecords : 0);
            
            // 已完成充值数
            Integer paidRecords = rechargeRecordMapper.countByPaymentStatus("paid");
            statistics.put("paidRecords", paidRecords != null ? paidRecords : 0);
            
            // 失败充值数
            Integer failedRecords = rechargeRecordMapper.countByPaymentStatus("failed");
            statistics.put("failedRecords", failedRecords != null ? failedRecords : 0);
            
            return statistics;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public Integer calculateRechargePoints(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        
        // 基础积分：1元 = 10积分
        BigDecimal basePoints = amount.multiply(DEFAULT_POINTS_RATE);
        
        // 充值奖励规则
        BigDecimal bonusPoints = BigDecimal.ZERO;
        if (amount.compareTo(new BigDecimal("1000")) >= 0) {
            // 充值1000元以上额外奖励20%积分
            bonusPoints = basePoints.multiply(new BigDecimal("0.2"));
        } else if (amount.compareTo(new BigDecimal("500")) >= 0) {
            // 充值500元以上额外奖励15%积分
            bonusPoints = basePoints.multiply(new BigDecimal("0.15"));
        } else if (amount.compareTo(new BigDecimal("200")) >= 0) {
            // 充值200元以上额外奖励10%积分
            bonusPoints = basePoints.multiply(new BigDecimal("0.1"));
        } else if (amount.compareTo(new BigDecimal("100")) >= 0) {
            // 充值100元以上额外奖励5%积分
            bonusPoints = basePoints.multiply(new BigDecimal("0.05"));
        }
        
        return basePoints.add(bonusPoints).intValue();
    }
    
    @Override
    public BigDecimal getCurrentPointsRate() {
        return DEFAULT_POINTS_RATE;
    }
    
    @Override
    public String generateTransactionId() {
        // 生成格式：RC + 时间戳 + 4位随机数
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        int random = (int) (Math.random() * 9000) + 1000; // 1000-9999
        return "RC" + timestamp + random;
    }
}