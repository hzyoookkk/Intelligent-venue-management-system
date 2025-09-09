package com.example.controller;

import com.example.entity.RechargeRecord;
import com.example.service.RechargeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recharge")
public class RechargeController {
    
    @Resource
    private RechargeService rechargeService;
    
    /**
     * 创建充值订单
     */
    @PostMapping("/create")
    public Map<String, Object> createRechargeOrder(
            @RequestParam Integer memberId,
            @RequestParam BigDecimal amount,
            @RequestParam String paymentMethod) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (memberId == null || amount == null || paymentMethod == null) {
            response.put("success", false);
            response.put("message", "参数不能为空");
            return response;
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            response.put("success", false);
            response.put("message", "充值金额必须大于0");
            return response;
        }
        
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            response.put("success", false);
            response.put("message", "单次充值金额不能超过10000元");
            return response;
        }
        
        RechargeRecord record = rechargeService.createRechargeOrder(memberId, amount, paymentMethod);
        if (record != null) {
            response.put("success", true);
            response.put("message", "充值订单创建成功");
            response.put("data", record);
        } else {
            response.put("success", false);
            response.put("message", "创建充值订单失败");
        }
        
        return response;
    }
    
    /**
     * 支付回调处理
     */
    @PostMapping("/callback")
    public Map<String, Object> paymentCallback(
            @RequestParam String transactionId,
            @RequestParam String paymentStatus) {
        
        Map<String, Object> response = new HashMap<>();
        
        String result = rechargeService.processPaymentCallback(transactionId, paymentStatus);
        if (result == null) {
            response.put("success", true);
            response.put("message", "支付回调处理成功");
        } else {
            response.put("success", false);
            response.put("message", result);
        }
        
        return response;
    }
    
    /**
     * 手动确认充值（管理员功能）
     */
    @PostMapping("/confirm/{rechargeId}")
    public Map<String, Object> confirmRecharge(@PathVariable Integer rechargeId) {
        Map<String, Object> response = new HashMap<>();
        
        String result = rechargeService.confirmRecharge(rechargeId);
        if (result == null) {
            response.put("success", true);
            response.put("message", "充值确认成功");
        } else {
            response.put("success", false);
            response.put("message", result);
        }
        
        return response;
    }
    
    /**
     * 充值退款（管理员功能）
     */
    @PostMapping("/refund/{rechargeId}")
    public Map<String, Object> refundRecharge(
            @PathVariable Integer rechargeId,
            @RequestParam(required = false) String reason) {
        
        Map<String, Object> response = new HashMap<>();
        
        String result = rechargeService.refundRecharge(rechargeId, reason);
        if (result == null) {
            response.put("success", true);
            response.put("message", "退款处理成功");
        } else {
            response.put("success", false);
            response.put("message", result);
        }
        
        return response;
    }
    
    /**
     * 根据ID查询充值记录
     */
    @GetMapping("/{rechargeId}")
    public Map<String, Object> getRechargeRecord(@PathVariable Integer rechargeId) {
        Map<String, Object> response = new HashMap<>();
        
        RechargeRecord record = rechargeService.getRechargeRecordById(rechargeId);
        if (record != null) {
            response.put("success", true);
            response.put("data", record);
        } else {
            response.put("success", false);
            response.put("message", "充值记录不存在");
        }
        
        return response;
    }
    
    /**
     * 根据交易流水号查询充值记录
     */
    @GetMapping("/transaction/{transactionId}")
    public Map<String, Object> getRechargeRecordByTransaction(@PathVariable String transactionId) {
        Map<String, Object> response = new HashMap<>();
        
        RechargeRecord record = rechargeService.getRechargeRecordByTransactionId(transactionId);
        if (record != null) {
            response.put("success", true);
            response.put("data", record);
        } else {
            response.put("success", false);
            response.put("message", "充值记录不存在");
        }
        
        return response;
    }
    
    /**
     * 获取会员充值记录列表
     */
    @GetMapping("/member/{memberId}")
    public Map<String, Object> getMemberRechargeRecords(
            @PathVariable Integer memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        Map<String, Object> response = new HashMap<>();
        
        List<RechargeRecord> records = rechargeService.getMemberRechargeRecords(memberId, page, size);
        if (records != null) {
            response.put("success", true);
            response.put("data", records);
            response.put("page", page);
            response.put("size", size);
        } else {
            response.put("success", false);
            response.put("message", "获取充值记录失败");
        }
        
        return response;
    }
    
    /**
     * 获取所有充值记录（管理员功能）
     */
    @GetMapping("/all")
    public Map<String, Object> getAllRechargeRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String paymentStatus) {
        
        Map<String, Object> response = new HashMap<>();
        
        List<RechargeRecord> records = rechargeService.getAllRechargeRecords(page, size, paymentStatus);
        if (records != null) {
            response.put("success", true);
            response.put("data", records);
            response.put("page", page);
            response.put("size", size);
            response.put("paymentStatus", paymentStatus);
        } else {
            response.put("success", false);
            response.put("message", "获取充值记录失败");
        }
        
        return response;
    }
    
    /**
     * 获取会员充值统计信息
     */
    @GetMapping("/statistics/member/{memberId}")
    public Map<String, Object> getMemberRechargeStatistics(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        Map<String, Object> statistics = rechargeService.getMemberRechargeStatistics(memberId);
        if (statistics != null) {
            response.put("success", true);
            response.put("data", statistics);
        } else {
            response.put("success", false);
            response.put("message", "获取充值统计失败");
        }
        
        return response;
    }
    
    /**
     * 获取系统充值统计信息（管理员功能）
     */
    @GetMapping("/statistics/system")
    public Map<String, Object> getSystemRechargeStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        Map<String, Object> statistics = rechargeService.getSystemRechargeStatistics();
        if (statistics != null) {
            response.put("success", true);
            response.put("data", statistics);
        } else {
            response.put("success", false);
            response.put("message", "获取系统统计失败");
        }
        
        return response;
    }
    
    /**
     * 计算充值积分
     */
    @GetMapping("/calculate-points")
    public Map<String, Object> calculateRechargePoints(@RequestParam BigDecimal amount) {
        Map<String, Object> response = new HashMap<>();
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            response.put("success", false);
            response.put("message", "充值金额必须大于0");
            return response;
        }
        
        Integer points = rechargeService.calculateRechargePoints(amount);
        BigDecimal rate = rechargeService.getCurrentPointsRate();
        
        response.put("success", true);
        response.put("data", Map.of(
            "amount", amount,
            "points", points,
            "rate", rate,
            "description", "充值" + amount + "元可获得" + points + "积分"
        ));
        
        return response;
    }
    
    /**
     * 获取充值积分规则
     */
    @GetMapping("/rules")
    public Map<String, Object> getRechargeRules() {
        Map<String, Object> response = new HashMap<>();
        
        Map<String, Object> rules = new HashMap<>();
        rules.put("baseRate", rechargeService.getCurrentPointsRate());
        rules.put("description", "基础兑换比例：1元 = " + rechargeService.getCurrentPointsRate() + "积分");
        
        Map<String, String> bonusRules = new HashMap<>();
        bonusRules.put("100-199元", "额外奖励5%积分");
        bonusRules.put("200-499元", "额外奖励10%积分");
        bonusRules.put("500-999元", "额外奖励15%积分");
        bonusRules.put("1000元以上", "额外奖励20%积分");
        rules.put("bonusRules", bonusRules);
        
        response.put("success", true);
        response.put("data", rules);
        
        return response;
    }
}