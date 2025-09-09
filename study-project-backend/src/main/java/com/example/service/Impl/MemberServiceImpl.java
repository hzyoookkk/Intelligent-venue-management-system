package com.example.service.Impl;

import com.example.entity.Member;
import com.example.entity.MemberPointsRecord;
import com.example.mapper.MemberMapper;
import com.example.mapper.MemberPointsRecordMapper;
import com.example.service.MemberLevelService;
import com.example.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class MemberServiceImpl implements MemberService {
    
    @Resource
    private MemberMapper memberMapper;
    
    @Resource
    private MemberPointsRecordMapper memberPointsRecordMapper;
    
    @Resource
    private MemberLevelService memberLevelService;
    
    @Resource
    private PasswordEncoder passwordEncoder;
    
    // 邮箱格式验证正则表达式
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$";
    // 手机号格式验证正则表达式
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    
    @Override
    public String registerMember(String username, String password, String email, String phone) {
        // 验证输入信息
        String validationResult = validateMemberInfo(username, email, phone);
        if (validationResult != null) {
            return validationResult;
        }
        
        // 创建新会员
        Member member = new Member();
        member.setUsername(username);
        member.setPassword(passwordEncoder.encode(password));
        member.setEmail(email);
        member.setPhone(phone);
        member.setRegisterTime(LocalDateTime.now());
        member.setLevel("普通会员");
        member.setPoints(0);
        
        try {
            int result = memberMapper.createMember(member);
            if (result > 0) {
                return null; // 注册成功
            } else {
                return "注册失败，请稍后重试";
            }
        } catch (Exception e) {
            return "注册失败：" + e.getMessage();
        }
    }
    
    @Override
    public Member getMemberById(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        return memberMapper.findMemberById(memberId);
    }
    
    @Override
    public Member getMemberByNameOrEmail(String usernameOrEmail) {
        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            return null;
        }
        return memberMapper.findMemberByNameOrEmail(usernameOrEmail);
    }
    
    @Override
    public String updateMemberInfo(Member member) {
        if (member == null || member.getMemberId() == null) {
            return "会员信息不能为空";
        }
        
        // 验证更新的信息
        if (member.getEmail() != null && !Pattern.matches(EMAIL_REGEX, member.getEmail())) {
            return "邮箱格式不正确";
        }
        
        if (member.getPhone() != null && !Pattern.matches(PHONE_REGEX, member.getPhone())) {
            return "手机号格式不正确";
        }
        
        try {
            int result = memberMapper.updateMember(member);
            if (result > 0) {
                return null; // 更新成功
            } else {
                return "更新失败，会员不存在";
            }
        } catch (Exception e) {
            return "更新失败：" + e.getMessage();
        }
    }
    
    @Override
    public String updateMemberLevel(Integer memberId, String level) {
        if (memberId == null || level == null || level.trim().isEmpty()) {
            return "参数不能为空";
        }
        
        try {
            int result = memberMapper.updateMemberLevel(memberId, level);
            if (result > 0) {
                return null; // 更新成功
            } else {
                return "更新失败，会员不存在";
            }
        } catch (Exception e) {
            return "更新失败：" + e.getMessage();
        }
    }
    
    @Override
    public String updateMemberPoints(Integer memberId, Integer pointsChange) {
        if (memberId == null || pointsChange == null) {
            return "参数不能为空";
        }
        
        // 获取当前会员信息
        Member member = memberMapper.findMemberById(memberId);
        if (member == null) {
            return "会员不存在";
        }
        
        // 计算新的积分值
        int newPoints = member.getPoints() + pointsChange;
        if (newPoints < 0) {
            return "积分不足";
        }
        
        try {
            int result = memberMapper.updateMemberPoints(memberId, newPoints);
            if (result > 0) {
                return null; // 更新成功
            } else {
                return "更新失败";
            }
        } catch (Exception e) {
            return "更新失败：" + e.getMessage();
        }
    }
    
    @Override
    public List<Member> getAllMembers() {
        return memberMapper.getAllMembers();
    }
    
    @Override
    public List<Member> getMembersByLevel(String level) {
        if (level == null || level.trim().isEmpty()) {
            return null;
        }
        return memberMapper.getMembersByLevel(level);
    }
    
    @Override
    public String validateMemberInfo(String username, String email, String phone) {
        // 验证用户名
        if (username == null || username.trim().isEmpty()) {
            return "用户名不能为空";
        }
        if (username.length() < 2 || username.length() > 20) {
            return "用户名长度应在2-20个字符之间";
        }
        if (memberMapper.checkUsernameExists(username) > 0) {
            return "用户名已存在";
        }
        
        // 验证邮箱
        if (email != null && !email.trim().isEmpty()) {
            if (!Pattern.matches(EMAIL_REGEX, email)) {
                return "邮箱格式不正确";
            }
            if (memberMapper.checkEmailExists(email) > 0) {
                return "邮箱已被注册";
            }
        }
        
        // 验证手机号（可选字段）
        if (phone != null && !phone.trim().isEmpty()) {
            if (!Pattern.matches(PHONE_REGEX, phone)) {
                return "手机号格式不正确";
            }
            if (memberMapper.checkPhoneExists(phone) > 0) {
                return "手机号已被注册";
            }
        }
        
        return null; // 验证通过
    }
    
    @Override
    public boolean resetMemberPassword(String email, String newPassword) {
        if (email == null || newPassword == null) {
            return false;
        }
        
        String encodedPassword = passwordEncoder.encode(newPassword);
        return memberMapper.resetMemberPassword(encodedPassword, email) > 0;
    }
    
    @Override
    @Transactional
    public String addMemberPoints(Integer memberId, Integer points, String description, String orderId) {
        if (memberId == null || points == null || points <= 0) {
            return "参数无效";
        }
        
        try {
            // 获取当前会员信息
            Member member = memberMapper.findMemberById(memberId);
            if (member == null) {
                return "会员不存在";
            }
            
            int pointsBefore = member.getPoints();
            int pointsAfter = pointsBefore + points;
            
            // 更新会员积分
            int updateResult = memberMapper.updateMemberPoints(memberId, pointsAfter);
            if (updateResult <= 0) {
                return "积分更新失败";
            }
            
            // 记录积分变动
            MemberPointsRecord record = new MemberPointsRecord(
                memberId, "earn", points, pointsBefore, pointsAfter, description
            );
            record.setRelatedOrderId(orderId);
            
            int recordResult = memberPointsRecordMapper.insertPointsRecord(record);
            if (recordResult <= 0) {
                throw new RuntimeException("积分记录创建失败");
            }
            
            // 检查是否需要升级等级
            String upgradeResult = memberLevelService.checkAndUpgradeMemberLevel(memberId, pointsAfter);
            if (upgradeResult != null && upgradeResult.contains("恭喜")) {
                // 等级升级成功，可以记录日志或通知
                System.out.println("会员" + memberId + "等级升级：" + upgradeResult);
            }
            
            return null; // 成功
        } catch (Exception e) {
            return "积分增加失败：" + e.getMessage();
        }
    }
    
    @Override
    @Transactional
    public String deductMemberPoints(Integer memberId, Integer points, String description, String orderId) {
        if (memberId == null || points == null || points <= 0) {
            return "参数无效";
        }
        
        try {
            // 获取当前会员信息
            Member member = memberMapper.findMemberById(memberId);
            if (member == null) {
                return "会员不存在";
            }
            
            int pointsBefore = member.getPoints();
            if (pointsBefore < points) {
                return "积分不足";
            }
            
            int pointsAfter = pointsBefore - points;
            
            // 更新会员积分
            int updateResult = memberMapper.updateMemberPoints(memberId, pointsAfter);
            if (updateResult <= 0) {
                return "积分更新失败";
            }
            
            // 记录积分变动
            MemberPointsRecord record = new MemberPointsRecord(
                memberId, "spend", -points, pointsBefore, pointsAfter, description
            );
            record.setRelatedOrderId(orderId);
            
            int recordResult = memberPointsRecordMapper.insertPointsRecord(record);
            if (recordResult <= 0) {
                throw new RuntimeException("积分记录创建失败");
            }
            
            // 积分扣除后一般不会升级，但可能会降级（如果有降级机制的话）
            // 这里暂时不实现降级逻辑
            
            return null; // 成功
        } catch (Exception e) {
            return "积分扣除失败：" + e.getMessage();
        }
    }
    
    @Override
    public List<MemberPointsRecord> getMemberPointsRecords(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        return memberPointsRecordMapper.findRecordsByMemberId(memberId);
    }
    
    @Override
    public Map<String, Object> getMemberPointsStatistics(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        
        try {
            Member member = memberMapper.findMemberById(memberId);
            if (member == null) {
                return null;
            }
            
            Integer totalEarned = memberPointsRecordMapper.getTotalEarnedPoints(memberId);
            Integer totalSpent = memberPointsRecordMapper.getTotalSpentPoints(memberId);
            Integer recordCount = memberPointsRecordMapper.countRecordsByMemberId(memberId);
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalPoints", member.getPoints());
            statistics.put("totalEarned", totalEarned != null ? totalEarned : 0);
            statistics.put("totalSpent", totalSpent != null ? totalSpent : 0);
            statistics.put("totalRecords", recordCount != null ? recordCount : 0);
            statistics.put("memberLevel", member.getLevel());
            
            // 计算本月积分变化
            // 这里简化处理，可以后续扩展为真正的月度统计
            statistics.put("monthlyChange", 0);
            
            return statistics;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getMemberStatistics(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        
        try {
            Member member = memberMapper.findMemberById(memberId);
            if (member == null) {
                return null;
            }
            
            Map<String, Object> statistics = new HashMap<>();
            
            // 基本信息
            statistics.put("memberId", member.getMemberId());
            statistics.put("username", member.getUsername());
            statistics.put("level", member.getLevel());
            statistics.put("points", member.getPoints());
            statistics.put("registerTime", member.getRegisterTime());
            
            // 积分统计
            Integer totalEarned = memberPointsRecordMapper.getTotalEarnedPoints(memberId);
            Integer totalSpent = memberPointsRecordMapper.getTotalSpentPoints(memberId);
            Integer recordCount = memberPointsRecordMapper.countRecordsByMemberId(memberId);
            
            Map<String, Object> pointsStats = new HashMap<>();
            pointsStats.put("current", member.getPoints());
            pointsStats.put("totalEarned", totalEarned != null ? totalEarned : 0);
            pointsStats.put("totalSpent", totalSpent != null ? totalSpent : 0);
            pointsStats.put("recordCount", recordCount != null ? recordCount : 0);
            statistics.put("pointsStatistics", pointsStats);
            
            // 活动统计 - 默认值，如果有相关服务可以调用
            Map<String, Object> activityStats = new HashMap<>();
            activityStats.put("totalParticipated", 0);
            activityStats.put("totalCreated", 0);
            activityStats.put("totalReviews", 0);
            statistics.put("activityStatistics", activityStats);
            
            // 预约统计 - 默认值，如果有相关服务可以调用
            Map<String, Object> bookingStats = new HashMap<>();
            bookingStats.put("totalBookings", 0);
            bookingStats.put("completedBookings", 0);
            bookingStats.put("cancelledBookings", 0);
            statistics.put("bookingStatistics", bookingStats);
            
            // 套餐统计 - 默认值，如果有相关服务可以调用
            Map<String, Object> packageStats = new HashMap<>();
            packageStats.put("totalPurchased", 0);
            packageStats.put("totalUsed", 0);
            packageStats.put("activePackages", 0);
            statistics.put("packageStatistics", packageStats);
            
            return statistics;
        } catch (Exception e) {
            return null;
        }
    }
}