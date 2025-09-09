package com.example.service;

import com.example.entity.Member;
import java.util.List;

public interface MemberService {
    
    /**
     * 会员注册
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @param phone 手机号
     * @return 注册结果信息
     */
    String registerMember(String username, String password, String email, String phone);
    
    /**
     * 根据会员ID获取会员信息
     * @param memberId 会员ID
     * @return 会员信息
     */
    Member getMemberById(Integer memberId);
    
    /**
     * 根据用户名或邮箱获取会员信息
     * @param usernameOrEmail 用户名或邮箱
     * @return 会员信息
     */
    Member getMemberByNameOrEmail(String usernameOrEmail);
    
    /**
     * 更新会员信息
     * @param member 会员信息
     * @return 更新结果
     */
    String updateMemberInfo(Member member);
    
    /**
     * 更新会员等级
     * @param memberId 会员ID
     * @param level 新等级
     * @return 更新结果
     */
    String updateMemberLevel(Integer memberId, String level);
    
    /**
     * 更新会员积分
     * @param memberId 会员ID
     * @param points 积分变化量（可为负数）
     * @return 更新结果
     */
    String updateMemberPoints(Integer memberId, Integer points);
    
    /**
     * 获取所有会员列表（管理员功能）
     * @return 会员列表
     */
    List<Member> getAllMembers();
    
    /**
     * 根据等级获取会员列表
     * @param level 会员等级
     * @return 会员列表
     */
    List<Member> getMembersByLevel(String level);
    
    /**
     * 验证会员信息的有效性
     * @param username 用户名
     * @param email 邮箱
     * @param phone 手机号
     * @return 验证结果
     */
    String validateMemberInfo(String username, String email, String phone);
    
    /**
     * 重置会员密码
     * @param email 邮箱
     * @param newPassword 新密码
     * @return 重置结果
     */
    boolean resetMemberPassword(String email, String newPassword);
    
    /**
     * 增加会员积分并记录
     * @param memberId 会员ID
     * @param points 积分数量
     * @param description 积分描述
     * @param orderId 关联订单ID（可选）
     * @return 操作结果
     */
    String addMemberPoints(Integer memberId, Integer points, String description, String orderId);
    
    /**
     * 扣除会员积分并记录
     * @param memberId 会员ID
     * @param points 积分数量
     * @param description 积分描述
     * @param orderId 关联订单ID（可选）
     * @return 操作结果
     */
    String deductMemberPoints(Integer memberId, Integer points, String description, String orderId);
    
    /**
     * 获取会员积分记录
     * @param memberId 会员ID
     * @return 积分记录列表
     */
    List<com.example.entity.MemberPointsRecord> getMemberPointsRecords(Integer memberId);
    
    /**
     * 获取会员积分统计信息
     * @param memberId 会员ID
     * @return 积分统计信息
     */
    java.util.Map<String, Object> getMemberPointsStatistics(Integer memberId);
    
    /**
     * 获取会员综合统计信息
     * @param memberId 会员ID
     * @return 综合统计信息
     */
    java.util.Map<String, Object> getMemberStatistics(Integer memberId);
}