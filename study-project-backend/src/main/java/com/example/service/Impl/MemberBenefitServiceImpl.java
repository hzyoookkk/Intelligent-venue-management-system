package com.example.service.Impl;

import com.example.entity.MemberBenefit;
import com.example.mapper.MemberBenefitMapper;
import com.example.service.MemberBenefitService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberBenefitServiceImpl implements MemberBenefitService {
    
    @Resource
    private MemberBenefitMapper memberBenefitMapper;
    
    @Override
    public String createMemberBenefit(MemberBenefit memberBenefit) {
        try {
            // 验证必填字段
            if (memberBenefit.getBenefitName() == null || memberBenefit.getBenefitName().isEmpty()) {
                return "权益名称不能为空";
            }
            
            if (memberBenefit.getBenefitType() == null || memberBenefit.getBenefitType().isEmpty()) {
                return "权益类型不能为空";
            }
            
            if (memberBenefit.getTargetLevel() == null || memberBenefit.getTargetLevel().isEmpty()) {
                return "适用会员等级不能为空";
            }
            
            int result = memberBenefitMapper.insertMemberBenefit(memberBenefit);
            return result > 0 ? null : "创建权益失败";
        } catch (Exception e) {
            return "创建权益失败：" + e.getMessage();
        }
    }
    
    @Override
    public MemberBenefit getMemberBenefitById(Integer benefitId) {
        try {
            return memberBenefitMapper.findMemberBenefitById(benefitId);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<MemberBenefit> getMemberBenefitsByLevel(String level) {
        try {
            return memberBenefitMapper.findMemberBenefitsByLevel(level);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public List<MemberBenefit> getAllMemberBenefits() {
        try {
            return memberBenefitMapper.findAllMemberBenefits();
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public String updateMemberBenefit(MemberBenefit memberBenefit) {
        try {
            // 验证权益是否存在
            MemberBenefit existing = memberBenefitMapper.findMemberBenefitById(memberBenefit.getBenefitId());
            if (existing == null) {
                return "权益不存在";
            }
            
            // 验证必填字段
            if (memberBenefit.getBenefitName() == null || memberBenefit.getBenefitName().isEmpty()) {
                return "权益名称不能为空";
            }
            
            if (memberBenefit.getBenefitType() == null || memberBenefit.getBenefitType().isEmpty()) {
                return "权益类型不能为空";
            }
            
            if (memberBenefit.getTargetLevel() == null || memberBenefit.getTargetLevel().isEmpty()) {
                return "适用会员等级不能为空";
            }
            
            int result = memberBenefitMapper.updateMemberBenefit(memberBenefit);
            return result > 0 ? null : "更新权益失败";
        } catch (Exception e) {
            return "更新权益失败：" + e.getMessage();
        }
    }
    
    @Override
    public String deleteMemberBenefit(Integer benefitId) {
        try {
            // 验证权益是否存在
            MemberBenefit existing = memberBenefitMapper.findMemberBenefitById(benefitId);
            if (existing == null) {
                return "权益不存在";
            }
            
            int result = memberBenefitMapper.deleteMemberBenefit(benefitId);
            return result > 0 ? null : "删除权益失败";
        } catch (Exception e) {
            return "删除权益失败：" + e.getMessage();
        }
    }
    
    @Override
    public String updateMemberBenefitStatus(Integer benefitId, String status) {
        try {
            // 验证权益是否存在
            MemberBenefit existing = memberBenefitMapper.findMemberBenefitById(benefitId);
            if (existing == null) {
                return "权益不存在";
            }
            
            // 验证状态值
            if (!"active".equals(status) && !"inactive".equals(status)) {
                return "状态值无效";
            }
            
            int result = memberBenefitMapper.updateMemberBenefitStatus(benefitId, status);
            return result > 0 ? null : "更新状态失败";
        } catch (Exception e) {
            return "更新状态失败：" + e.getMessage();
        }
    }
}