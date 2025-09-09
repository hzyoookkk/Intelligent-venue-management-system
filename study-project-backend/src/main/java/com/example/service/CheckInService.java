package com.example.service;

import com.example.entity.CheckInRecord;

import java.util.List;
import java.util.Map;

public interface CheckInService {
    
    /**
     * 会员签到
     * @param memberId 会员ID
     * @return 签到结果信息，null表示成功，非null表示失败原因
     */
    String checkIn(Integer memberId);
    
    /**
     * 检查今日是否已签到
     * @param memberId 会员ID
     * @return true表示已签到，false表示未签到
     */
    boolean hasCheckedInToday(Integer memberId);
    
    /**
     * 获取会员签到记录
     * @param memberId 会员ID
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 签到记录列表
     */
    List<CheckInRecord> getCheckInRecords(Integer memberId, Integer page, Integer size);
    
    /**
     * 获取会员签到统计信息
     * @param memberId 会员ID
     * @return 统计信息
     */
    Map<String, Object> getCheckInStatistics(Integer memberId);
    
    /**
     * 计算签到奖励积分
     * @param consecutiveDays 连续签到天数
     * @return 奖励积分
     */
    int calculateCheckInPoints(int consecutiveDays);
}