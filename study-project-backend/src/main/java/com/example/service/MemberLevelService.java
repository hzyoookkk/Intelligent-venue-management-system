package com.example.service;

import com.example.entity.MemberLevel;
import java.util.List;
import java.util.Map;

public interface MemberLevelService {
    
    /**
     * 创建会员等级
     * @param memberLevel 等级信息
     * @return 创建结果
     */
    String createMemberLevel(MemberLevel memberLevel);
    
    /**
     * 根据ID获取会员等级
     * @param levelId 等级ID
     * @return 等级信息
     */
    MemberLevel getMemberLevelById(Integer levelId);
    
    /**
     * 根据等级名称获取会员等级
     * @param levelName 等级名称
     * @return 等级信息
     */
    MemberLevel getMemberLevelByName(String levelName);
    
    /**
     * 获取所有启用的会员等级
     * @return 等级列表
     */
    List<MemberLevel> getActiveMemberLevels();
    
    /**
     * 获取所有会员等级（管理员功能）
     * @return 等级列表
     */
    List<MemberLevel> getAllMemberLevels();
    
    /**
     * 更新会员等级
     * @param memberLevel 等级信息
     * @return 更新结果
     */
    String updateMemberLevel(MemberLevel memberLevel);
    
    /**
     * 删除会员等级
     * @param levelId 等级ID
     * @return 删除结果
     */
    String deleteMemberLevel(Integer levelId);
    
    /**
     * 启用/禁用会员等级
     * @param levelId 等级ID
     * @param status 状态
     * @return 操作结果
     */
    String updateMemberLevelStatus(Integer levelId, String status);
    
    /**
     * 根据积分获取应该的会员等级
     * @param points 积分
     * @return 等级信息
     */
    MemberLevel getLevelByPoints(Integer points);
    
    /**
     * 检查并升级会员等级
     * @param memberId 会员ID
     * @param currentPoints 当前积分
     * @return 升级结果信息
     */
    String checkAndUpgradeMemberLevel(Integer memberId, Integer currentPoints);
    
    /**
     * 获取会员等级统计信息
     * @return 统计信息列表
     */
    List<Map<String, Object>> getMemberLevelStatistics();
    
    /**
     * 获取会员的等级升级历史
     * @param memberId 会员ID
     * @return 升级历史列表
     */
    List<Map<String, Object>> getMemberLevelHistory(Integer memberId);
    
    /**
     * 获取所有等级升级历史（管理员功能）
     * @return 升级历史列表
     */
    List<Map<String, Object>> getAllLevelUpgradeHistory();
}