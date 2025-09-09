package com.example.service.Impl;

import com.example.entity.Member;
import com.example.entity.MemberLevel;
import com.example.mapper.MemberLevelMapper;
import com.example.mapper.MemberMapper;
import com.example.service.MemberLevelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class MemberLevelServiceImpl implements MemberLevelService {
    
    @Resource
    private MemberLevelMapper memberLevelMapper;
    
    @Resource
    private MemberMapper memberMapper;
    
    @Override
    public String createMemberLevel(MemberLevel memberLevel) {
        try {
            // 验证必填字段
            if (memberLevel.getLevelName() == null || memberLevel.getLevelName().trim().isEmpty()) {
                return "等级名称不能为空";
            }
            
            if (memberLevel.getMinPoints() == null || memberLevel.getMinPoints() < 0) {
                return "最低积分不能为空且不能小于0";
            }
            
            // 检查等级名称是否已存在
            if (memberLevelMapper.checkLevelNameExists(memberLevel.getLevelName(), 0) > 0) {
                return "等级名称已存在";
            }
            
            // 设置默认值
            if (memberLevel.getStatus() == null) {
                memberLevel.setStatus("active");
            }
            if (memberLevel.getSortOrder() == null) {
                memberLevel.setSortOrder(0);
            }
            if (memberLevel.getDiscountRate() == null) {
                memberLevel.setDiscountRate(0.0);
            }
            if (memberLevel.getPriorityBooking() == null) {
                memberLevel.setPriorityBooking(0);
            }
            if (memberLevel.getFreeBookingTimes() == null) {
                memberLevel.setFreeBookingTimes(0);
            }
            
            memberLevel.setCreateTime(new Date());
            memberLevel.setUpdateTime(new Date());
            
            int result = memberLevelMapper.insertMemberLevel(memberLevel);
            return result > 0 ? null : "创建等级失败";
        } catch (Exception e) {
            return "创建等级失败：" + e.getMessage();
        }
    }
    
    @Override
    public MemberLevel getMemberLevelById(Integer levelId) {
        try {
            return memberLevelMapper.findMemberLevelById(levelId);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public MemberLevel getMemberLevelByName(String levelName) {
        try {
            return memberLevelMapper.findMemberLevelByName(levelName);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<MemberLevel> getActiveMemberLevels() {
        try {
            return memberLevelMapper.findActiveMemberLevels();
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<MemberLevel> getAllMemberLevels() {
        try {
            return memberLevelMapper.findAllMemberLevels();
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public String updateMemberLevel(MemberLevel memberLevel) {
        try {
            // 验证等级是否存在
            MemberLevel existing = memberLevelMapper.findMemberLevelById(memberLevel.getLevelId());
            if (existing == null) {
                return "等级不存在";
            }
            
            // 验证必填字段
            if (memberLevel.getLevelName() == null || memberLevel.getLevelName().trim().isEmpty()) {
                return "等级名称不能为空";
            }
            
            if (memberLevel.getMinPoints() == null || memberLevel.getMinPoints() < 0) {
                return "最低积分不能为空且不能小于0";
            }
            
            // 检查等级名称是否已存在（排除当前等级）
            if (memberLevelMapper.checkLevelNameExists(memberLevel.getLevelName(), memberLevel.getLevelId()) > 0) {
                return "等级名称已存在";
            }
            
            memberLevel.setUpdateTime(new Date());
            
            int result = memberLevelMapper.updateMemberLevel(memberLevel);
            return result > 0 ? null : "更新等级失败";
        } catch (Exception e) {
            return "更新等级失败：" + e.getMessage();
        }
    }
    
    @Override
    public String deleteMemberLevel(Integer levelId) {
        try {
            // 验证等级是否存在
            MemberLevel existing = memberLevelMapper.findMemberLevelById(levelId);
            if (existing == null) {
                return "等级不存在";
            }
            
            // 检查是否有会员使用此等级
            List<Member> membersWithLevel = memberMapper.getMembersByLevel(existing.getLevelName());
            if (membersWithLevel != null && !membersWithLevel.isEmpty()) {
                return "该等级下还有会员，无法删除";
            }
            
            int result = memberLevelMapper.deleteMemberLevel(levelId);
            return result > 0 ? null : "删除等级失败";
        } catch (Exception e) {
            return "删除等级失败：" + e.getMessage();
        }
    }
    
    @Override
    public String updateMemberLevelStatus(Integer levelId, String status) {
        try {
            // 验证等级是否存在
            MemberLevel existing = memberLevelMapper.findMemberLevelById(levelId);
            if (existing == null) {
                return "等级不存在";
            }
            
            // 验证状态值
            if (!"active".equals(status) && !"inactive".equals(status)) {
                return "状态值无效";
            }
            
            int result = memberLevelMapper.updateMemberLevelStatus(levelId, status);
            return result > 0 ? null : "更新状态失败";
        } catch (Exception e) {
            return "更新状态失败：" + e.getMessage();
        }
    }
    
    @Override
    public MemberLevel getLevelByPoints(Integer points) {
        try {
            return memberLevelMapper.findLevelByPoints(points);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    @Transactional
    public String checkAndUpgradeMemberLevel(Integer memberId, Integer currentPoints) {
        try {
            // 获取会员信息
            Member member = memberMapper.findMemberById(memberId);
            if (member == null) {
                return "会员不存在";
            }
            
            // 根据积分获取应该的等级
            MemberLevel targetLevel = memberLevelMapper.findLevelByPoints(currentPoints);
            if (targetLevel == null) {
                return "未找到匹配的等级";
            }
            
            // 检查是否需要升级
            String currentLevel = member.getLevel();
            if (targetLevel.getLevelName().equals(currentLevel)) {
                return null; // 无需升级
            }
            
            // 更新会员等级
            int updateResult = memberMapper.updateMemberLevel(memberId, targetLevel.getLevelName());
            if (updateResult <= 0) {
                return "等级更新失败";
            }
            
            // 记录升级历史
            int historyResult = memberLevelMapper.insertLevelUpgradeHistory(
                memberId, currentLevel, targetLevel.getLevelName(), 
                "积分达到" + currentPoints + "分", currentPoints, new Date()
            );
            
            if (historyResult <= 0) {
                // 升级历史记录失败不影响主流程
                System.err.println("升级历史记录失败，会员ID：" + memberId);
            }
            
            return "恭喜！您已升级为" + targetLevel.getLevelName();
        } catch (Exception e) {
            return "等级检查失败：" + e.getMessage();
        }
    }
    
    @Override
    public List<Map<String, Object>> getMemberLevelStatistics() {
        try {
            return memberLevelMapper.getMemberLevelStatistics();
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<Map<String, Object>> getMemberLevelHistory(Integer memberId) {
        try {
            return memberLevelMapper.getMemberLevelHistory(memberId);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<Map<String, Object>> getAllLevelUpgradeHistory() {
        try {
            return memberLevelMapper.getAllLevelUpgradeHistory();
        } catch (Exception e) {
            return null;
        }
    }
}