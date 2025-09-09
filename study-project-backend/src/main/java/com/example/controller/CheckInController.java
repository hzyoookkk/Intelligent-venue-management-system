package com.example.controller;

import com.example.entity.CheckInRecord;
import com.example.entity.RestBean;
import com.example.service.CheckInService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkin")
public class CheckInController {
    
    @Resource
    private CheckInService checkInService;
    
    /**
     * 会员签到
     */
    @PostMapping("/daily")
    public RestBean<String> dailyCheckIn(@RequestParam Integer memberId) {
        if (memberId == null) {
            return RestBean.failure(400, "会员ID不能为空");
        }
        
        String result = checkInService.checkIn(memberId);
        if (result == null) {
            return RestBean.success("签到成功！");
        } else {
            return RestBean.failure(400, result);
        }
    }
    
    /**
     * 检查今日签到状态
     */
    @GetMapping("/status")
    public RestBean<String> getCheckInStatus(@RequestParam Integer memberId) {
        if (memberId == null) {
            return RestBean.failure(400, "会员ID不能为空");
        }
        
        try {
            boolean hasCheckedIn = checkInService.hasCheckedInToday(memberId);
            Map<String, Object> status = Map.of(
                "hasCheckedInToday", hasCheckedIn,
                "memberId", memberId
            );
            return RestBean.success(status.toString());
        } catch (Exception e) {
            return RestBean.failure(500, "获取签到状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取签到记录
     */
    @GetMapping("/records")
    public RestBean<List<CheckInRecord>> getCheckInRecords(
            @RequestParam Integer memberId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        if (memberId == null) {
            return RestBean.failure(400, "会员ID不能为空");
        }
        
        try {
            List<CheckInRecord> records = checkInService.getCheckInRecords(memberId, page, size);
            return RestBean.success(records);
        } catch (Exception e) {
            return RestBean.failure(500, "获取签到记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取签到统计信息
     */
    @GetMapping("/statistics")
    public RestBean<Map<String, Object>> getCheckInStatistics(@RequestParam Integer memberId) {
        if (memberId == null) {
            return RestBean.failure(400, "会员ID不能为空");
        }
        
        try {
            Map<String, Object> statistics = checkInService.getCheckInStatistics(memberId);
            if (statistics != null) {
                return RestBean.success(statistics);
            } else {
                return RestBean.failure(404, "获取统计信息失败");
            }
        } catch (Exception e) {
            return RestBean.failure(500, "获取统计信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取签到积分规则
     */
    @GetMapping("/rules")
    public RestBean<Map<String, Object>> getCheckInRules() {
        try {
            Map<String, String> bonusRules = Map.of(
                "3days", "连续3天额外奖励10积分",
                "7days", "连续7天额外奖励20积分",
                "15days", "连续15天额外奖励30积分",
                "30days", "连续30天额外奖励50积分"
            );
            
            Map<String, Object> rules = Map.of(
                "basePoints", 10,
                "bonusRules", bonusRules,
                "description", "每日签到可获得基础积分，连续签到有额外奖励"
            );
            return RestBean.success(rules);
        } catch (Exception e) {
            return RestBean.failure(500, "获取签到规则失败：" + e.getMessage());
        }
    }
}