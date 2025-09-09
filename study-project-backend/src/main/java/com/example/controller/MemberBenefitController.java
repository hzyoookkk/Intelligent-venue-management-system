package com.example.controller;

import com.example.entity.MemberBenefit;
import com.example.entity.RestBean;
import com.example.service.MemberBenefitService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
@RequestMapping("/api/member-benefits")
public class MemberBenefitController {
    
    @Resource
    private MemberBenefitService memberBenefitService;
    
    /**
     * 创建会员权益（管理员功能）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> createMemberBenefit(@RequestBody MemberBenefit memberBenefit) {
        try {
            String result = memberBenefitService.createMemberBenefit(memberBenefit);
            if (result == null) {
                return RestBean.success("权益创建成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有权益列表（管理员功能）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getAllMemberBenefits() {
        try {
            List<MemberBenefit> benefits = memberBenefitService.getAllMemberBenefits();
            return RestBean.success(benefits);
        } catch (Exception e) {
            return RestBean.failure(500, "获取权益列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取权益信息
     */
    @GetMapping("/{benefitId}")
    public RestBean<Object> getMemberBenefitById(@PathVariable Integer benefitId) {
        try {
            MemberBenefit benefit = memberBenefitService.getMemberBenefitById(benefitId);
            if (benefit == null) {
                return RestBean.failure(404, "权益不存在");
            }
            return RestBean.success(benefit);
        } catch (Exception e) {
            return RestBean.failure(500, "获取权益信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据会员等级获取权益列表
     */
    @GetMapping("/level/{level}")
    public RestBean<Object> getMemberBenefitsByLevel(@PathVariable String level) {
        try {
            List<MemberBenefit> benefits = memberBenefitService.getMemberBenefitsByLevel(level);
            return RestBean.success(benefits);
        } catch (Exception e) {
            return RestBean.failure(500, "获取权益列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新权益信息（管理员功能）
     */
    @PutMapping("/{benefitId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberBenefit(
            @PathVariable Integer benefitId,
            @RequestBody MemberBenefit memberBenefit) {
        try {
            memberBenefit.setBenefitId(benefitId);
            String result = memberBenefitService.updateMemberBenefit(memberBenefit);
            if (result == null) {
                return RestBean.success("权益更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除权益（管理员功能）
     */
    @DeleteMapping("/{benefitId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> deleteMemberBenefit(@PathVariable Integer benefitId) {
        try {
            String result = memberBenefitService.deleteMemberBenefit(benefitId);
            if (result == null) {
                return RestBean.success("权益删除成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 启用/禁用权益（管理员功能）
     */
    @PutMapping("/{benefitId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberBenefitStatus(
            @PathVariable Integer benefitId,
            @RequestParam("status") String status) {
        try {
            String result = memberBenefitService.updateMemberBenefitStatus(benefitId, status);
            if (result == null) {
                return RestBean.success("状态更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
}