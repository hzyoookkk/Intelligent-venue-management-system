package com.example.service;

import com.example.entity.MemberBenefit;
import java.util.List;

public interface MemberBenefitService {
    
    /**
     * 创建会员权益
     * @param memberBenefit 权益信息
     * @return 创建结果
     */
    String createMemberBenefit(MemberBenefit memberBenefit);
    
    /**
     * 根据ID获取权益信息
     * @param benefitId 权益ID
     * @return 权益信息
     */
    MemberBenefit getMemberBenefitById(Integer benefitId);
    
    /**
     * 根据会员等级获取权益列表
     * @param level 会员等级
     * @return 权益列表
     */
    List<MemberBenefit> getMemberBenefitsByLevel(String level);
    
    /**
     * 获取所有权益列表
     * @return 权益列表
     */
    List<MemberBenefit> getAllMemberBenefits();
    
    /**
     * 更新权益信息
     * @param memberBenefit 权益信息
     * @return 更新结果
     */
    String updateMemberBenefit(MemberBenefit memberBenefit);
    
    /**
     * 删除权益
     * @param benefitId 权益ID
     * @return 删除结果
     */
    String deleteMemberBenefit(Integer benefitId);
    
    /**
     * 启用/禁用权益
     * @param benefitId 权益ID
     * @param status 状态
     * @return 操作结果
     */
    String updateMemberBenefitStatus(Integer benefitId, String status);
}