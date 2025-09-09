package com.example.service.Impl;

import com.example.entity.CheckInRecord;
import com.example.entity.Member;
import com.example.mapper.CheckInRecordMapper;
import com.example.mapper.MemberMapper;
import com.example.service.CheckInService;
import com.example.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CheckInServiceImpl implements CheckInService {
    
    @Resource
    private CheckInRecordMapper checkInRecordMapper;
    
    @Resource
    private MemberMapper memberMapper;
    
    @Resource
    private MemberService memberService;
    
    @Override
    @Transactional
    public String checkIn(Integer memberId) {
        if (memberId == null) {
            return "会员ID不能为空";
        }
        
        // 检查会员是否存在
        Member member = memberMapper.findMemberById(memberId);
        if (member == null) {
            return "会员不存在";
        }
        
        // 检查今日是否已签到
        if (hasCheckedInToday(memberId)) {
            return "今日已签到，请勿重复签到";
        }
        
        try {
            // 获取最近的签到记录
            CheckInRecord latestRecord = checkInRecordMapper.findLatestByMemberId(memberId);
            
            // 计算连续签到天数
            int consecutiveDays = calculateConsecutiveDays(latestRecord);
            
            // 计算奖励积分
            int pointsEarned = calculateCheckInPoints(consecutiveDays);
            
            // 创建签到记录
            CheckInRecord checkInRecord = new CheckInRecord(
                memberId, 
                pointsEarned, 
                consecutiveDays,
                "daily",
                consecutiveDays > 1
            );
            
            // 保存签到记录
            int recordResult = checkInRecordMapper.insertCheckInRecord(checkInRecord);
            if (recordResult <= 0) {
                return "签到记录保存失败";
            }
            
            // 增加会员积分
            String pointsResult = memberService.addMemberPoints(
                memberId, 
                pointsEarned, 
                "每日签到奖励（连续" + consecutiveDays + "天）", 
                null
            );
            
            if (pointsResult != null) {
                throw new RuntimeException("积分增加失败：" + pointsResult);
            }
            
            return null; // 签到成功
        } catch (Exception e) {
            return "签到失败：" + e.getMessage();
        }
    }
    
    @Override
    public boolean hasCheckedInToday(Integer memberId) {
        if (memberId == null) {
            return false;
        }
        
        Date today = new Date();
        CheckInRecord todayRecord = checkInRecordMapper.findByMemberIdAndDate(memberId, today);
        return todayRecord != null;
    }
    
    @Override
    public List<CheckInRecord> getCheckInRecords(Integer memberId, Integer page, Integer size) {
        if (memberId == null || page == null || size == null) {
            return null;
        }
        
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100; // 限制最大页面大小
        
        int offset = (page - 1) * size;
        return checkInRecordMapper.findByMemberId(memberId, offset, size);
    }
    
    @Override
    public Map<String, Object> getCheckInStatistics(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 总签到次数
            Integer totalCheckIns = checkInRecordMapper.countByMemberId(memberId);
            statistics.put("totalCheckIns", totalCheckIns != null ? totalCheckIns : 0);
            
            // 本月签到次数
            Integer thisMonthCheckIns = checkInRecordMapper.countThisMonthByMemberId(memberId);
            statistics.put("thisMonthCheckIns", thisMonthCheckIns != null ? thisMonthCheckIns : 0);
            
            // 最大连续签到天数
            Integer maxConsecutiveDays = checkInRecordMapper.getMaxConsecutiveDays(memberId);
            statistics.put("maxConsecutiveDays", maxConsecutiveDays != null ? maxConsecutiveDays : 0);
            
            // 当前连续签到天数
            CheckInRecord latestRecord = checkInRecordMapper.findLatestByMemberId(memberId);
            int currentConsecutiveDays = 0;
            if (latestRecord != null) {
                LocalDate today = LocalDate.now();
                LocalDate lastCheckInDate = latestRecord.getCheckInDate().toInstant()
                    .atZone(ZoneId.systemDefault()).toLocalDate();
                
                if (lastCheckInDate.equals(today) || lastCheckInDate.equals(today.minusDays(1))) {
                    currentConsecutiveDays = latestRecord.getConsecutiveDays();
                }
            }
            statistics.put("currentConsecutiveDays", currentConsecutiveDays);
            
            // 今日是否已签到
            statistics.put("hasCheckedInToday", hasCheckedInToday(memberId));
            
            return statistics;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public int calculateCheckInPoints(int consecutiveDays) {
        // 基础签到积分
        int basePoints = 10;
        
        // 连续签到奖励规则
        if (consecutiveDays >= 30) {
            return basePoints + 50; // 连续30天额外奖励50积分
        } else if (consecutiveDays >= 15) {
            return basePoints + 30; // 连续15天额外奖励30积分
        } else if (consecutiveDays >= 7) {
            return basePoints + 20; // 连续7天额外奖励20积分
        } else if (consecutiveDays >= 3) {
            return basePoints + 10; // 连续3天额外奖励10积分
        } else {
            return basePoints; // 基础积分
        }
    }
    
    /**
     * 计算连续签到天数
     */
    private int calculateConsecutiveDays(CheckInRecord latestRecord) {
        if (latestRecord == null) {
            return 1; // 首次签到
        }
        
        LocalDate today = LocalDate.now();
        LocalDate lastCheckInDate = latestRecord.getCheckInDate().toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDate();
        
        long daysBetween = ChronoUnit.DAYS.between(lastCheckInDate, today);
        
        if (daysBetween == 1) {
            // 连续签到
            return latestRecord.getConsecutiveDays() + 1;
        } else {
            // 中断了连续签到
            return 1;
        }
    }
}