package com.example.controller;

import com.example.entity.Member;
import com.example.entity.MemberPointsRecord;
import com.example.entity.RestBean;
import com.example.service.MemberService;
import com.example.service.MemberLevelService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@Validated
@RequestMapping("/api/members")
public class MemberController {
    
    @Resource
    private MemberService memberService;
    
    @Resource
    private MemberLevelService memberLevelService;
    
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+$";
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    
    /**
     * 会员注册
     */
    @PostMapping("/register")
    public RestBean<String> registerMember(@RequestBody Map<String, String> registerData) {
        try {
            if (registerData == null) {
                return RestBean.failure(400, "注册信息不能为空");
            }
            
            String username = registerData.get("username");
            String password = registerData.get("password");
            String email = registerData.get("email");
            String phone = registerData.get("phone");
            
            // 验证必填字段
            if (username == null || username.isEmpty()) {
                return RestBean.failure(400, "用户名不能为空");
            }
            
            if (password == null || password.isEmpty()) {
                return RestBean.failure(400, "密码不能为空");
            }
            
            if (email == null || email.isEmpty()) {
                return RestBean.failure(400, "邮箱不能为空");
            }
            
            // 验证邮箱格式
            if (!email.matches(EMAIL_REGEX)) {
                return RestBean.failure(400, "邮箱格式不正确");
            }
            
            // 验证手机号格式（如果提供）- 手机号为可选字段
            if (phone != null && !phone.isEmpty() && !phone.matches(PHONE_REGEX)) {
                return RestBean.failure(400, "手机号格式不正确");
            }
            
            String result = memberService.registerMember(username, password, email, phone);
            if (result == null) {
                return RestBean.success("注册成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "注册失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会员信息（会员查看自己的信息）
     */
    @GetMapping("/profile")
    public RestBean<Object> getMemberProfile(Principal principal) {
        if (principal == null) {
            return RestBean.failure(401, "未登录");
        }
        
        Member member = memberService.getMemberByNameOrEmail(principal.getName());
        if (member == null) {
            return RestBean.failure(404, "会员信息不存在");
        }
        
        System.out.println("=== 获取会员信息调试 ===");
        System.out.println("用户: " + principal.getName());
        System.out.println("头像URL: " + member.getAvatar());
        
        // 不返回密码信息
        member.setPassword(null);
        return RestBean.success(member);
    }
    
    /**
     * 根据会员ID获取会员信息（管理员功能）
     */
    @GetMapping("/{memberId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getMemberById(@PathVariable Integer memberId) {
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            return RestBean.failure(404, "会员信息不存在");
        }
        // 不返回密码信息
        member.setPassword(null);
        return RestBean.success(member);
    }
    
    /**
     * 更新会员信息
     */
    @PutMapping("/profile")
    public RestBean<String> updateMemberProfile(
            @RequestBody Map<String, Object> updateData,
            Principal principal) {
        
        if (principal == null) {
            return RestBean.failure(401, "未登录");
        }
        
        // 获取当前会员信息
        Member currentMember = memberService.getMemberByNameOrEmail(principal.getName());
        if (currentMember == null) {
            return RestBean.failure(404, "会员信息不存在");
        }
        
        try {
            // 更新允许修改的字段
            if (updateData.containsKey("phone")) {
                Object phoneObj = updateData.get("phone");
                if (phoneObj != null) {
                    String phone = String.valueOf(phoneObj);
                    if (!phone.matches(PHONE_REGEX)) {
                        return RestBean.failure(400, "手机号格式不正确");
                    }
                    currentMember.setPhone(phone);
                }
            }
            
            if (updateData.containsKey("email")) {
                Object emailObj = updateData.get("email");
                if (emailObj != null) {
                    String email = String.valueOf(emailObj);
                    if (!email.matches(EMAIL_REGEX)) {
                        return RestBean.failure(400, "邮箱格式不正确");
                    }
                    currentMember.setEmail(email);
                }
            }
            
            String result = memberService.updateMemberInfo(currentMember);
            if (result == null) {
                return RestBean.success("信息更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 管理员更新会员等级
     */
    @PutMapping("/{memberId}/level")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberLevel(
            @PathVariable Integer memberId,
            @RequestParam("level") String level) {
        
        try {
            if (memberId == null) {
                return RestBean.failure(400, "会员ID不能为空");
            }
            
            // 检查会员是否存在
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            if (level == null || level.isEmpty()) {
                return RestBean.failure(400, "会员等级不能为空");
            }
            
            String result = memberService.updateMemberLevel(memberId, level);
            if (result == null) {
                return RestBean.success("会员等级更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新会员积分
     */
    @PutMapping("/{memberId}/points")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberPoints(
            @PathVariable Integer memberId,
            @RequestParam("points") Integer pointsChange) {
        
        try {
            if (memberId == null) {
                return RestBean.failure(400, "会员ID不能为空");
            }
            
            // 检查会员是否存在
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            if (pointsChange == null) {
                return RestBean.failure(400, "积分变更值不能为空");
            }
            
            String result = memberService.updateMemberPoints(memberId, pointsChange);
            if (result == null) {
                return RestBean.success("积分更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有会员列表（管理员功能）
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getAllMembers() {
        try {
            List<Member> members = memberService.getAllMembers();
            if (members == null) {
                return RestBean.success(new ArrayList<>());
            }
            // 不返回密码信息
            members.forEach(member -> member.setPassword(null));
            return RestBean.success(members);
        } catch (Exception e) {
            return RestBean.failure(500, "获取会员列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据等级获取会员列表（管理员功能）
     */
    @GetMapping("/level/{level}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getMembersByLevel(@PathVariable String level) {
        try {
            if (level == null || level.isEmpty()) {
                return RestBean.failure(400, "会员等级不能为空");
            }
            
            List<Member> members = memberService.getMembersByLevel(level);
            if (members == null) {
                return RestBean.success(new ArrayList<>());
            }
            // 不返回密码信息
            members.forEach(member -> member.setPassword(null));
            return RestBean.success(members);
        } catch (Exception e) {
            return RestBean.failure(500, "获取会员列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 增加会员积分（管理员功能）
     */
    @PostMapping("/{memberId}/points/add")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> addMemberPoints(
            @PathVariable Integer memberId,
            @RequestParam("points") Integer points,
            @RequestParam("description") String description,
            @RequestParam(value = "orderId", required = false) String orderId) {
        try {
            String result = memberService.addMemberPoints(memberId, points, description, orderId);
            if (result == null) {
                return RestBean.success("积分增加成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "积分增加失败：" + e.getMessage());
        }
    }
    
    /**
     * 扣除会员积分（管理员功能）
     */
    @PostMapping("/{memberId}/points/deduct")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> deductMemberPoints(
            @PathVariable Integer memberId,
            @RequestParam("points") Integer points,
            @RequestParam("description") String description,
            @RequestParam(value = "orderId", required = false) String orderId) {
        try {
            String result = memberService.deductMemberPoints(memberId, points, description, orderId);
            if (result == null) {
                return RestBean.success("积分扣除成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "积分扣除失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会员积分记录
     */
    @GetMapping("/{memberId}/points/records")
    public RestBean<Object> getMemberPointsRecords(@PathVariable Integer memberId, Principal principal) {
        try {
            // 检查权限：只能查看自己的积分记录，除非是管理员
            if (!hasAdminRole(principal)) {
                Member currentMember = memberService.getMemberByNameOrEmail(principal.getName());
                if (currentMember == null || !currentMember.getMemberId().equals(memberId)) {
                    return RestBean.failure(403, "无权限查看此会员的积分记录");
                }
            }
            
            List<MemberPointsRecord> records = memberService.getMemberPointsRecords(memberId);
            return RestBean.success(records);
        } catch (Exception e) {
            return RestBean.failure(500, "获取积分记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会员积分统计
     */
    @GetMapping("/{memberId}/points/statistics")
    public RestBean<Object> getMemberPointsStatistics(@PathVariable Integer memberId, Principal principal) {
        try {
            // 检查权限：只能查看自己的积分统计，除非是管理员
            if (!hasAdminRole(principal)) {
                Member currentMember = memberService.getMemberByNameOrEmail(principal.getName());
                if (currentMember == null || !currentMember.getMemberId().equals(memberId)) {
                    return RestBean.failure(403, "无权限查看此会员的积分统计");
                }
            }
            
            Map<String, Object> statistics = memberService.getMemberPointsStatistics(memberId);
            if (statistics == null) {
                return RestBean.failure(404, "会员不存在");
            }
            return RestBean.success(statistics);
        } catch (Exception e) {
            return RestBean.failure(500, "获取积分统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前会员的积分记录
     */
    @GetMapping("/profile/points/records")
    public RestBean<Object> getCurrentMemberPointsRecords(Principal principal) {
        try {
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            List<MemberPointsRecord> records = memberService.getMemberPointsRecords(member.getMemberId());
            return RestBean.success(records);
        } catch (Exception e) {
            return RestBean.failure(500, "获取积分记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前会员的积分统计
     */
    @GetMapping("/profile/points/statistics")
    public RestBean<Object> getCurrentMemberPointsStatistics(Principal principal) {
        try {
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            Map<String, Object> statistics = memberService.getMemberPointsStatistics(member.getMemberId());
            return RestBean.success(statistics);
        } catch (Exception e) {
            return RestBean.failure(500, "获取积分统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前会员的等级升级历史
     */
    @GetMapping("/profile/level/history")
    public RestBean<Object> getCurrentMemberLevelHistory(Principal principal) {
        try {
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            List<Map<String, Object>> history = memberLevelService.getMemberLevelHistory(member.getMemberId());
            return RestBean.success(history);
        } catch (Exception e) {
            return RestBean.failure(500, "获取升级历史失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取当前会员的综合统计信息
     */
    @GetMapping("/profile/statistics")
    public RestBean<Object> getCurrentMemberStatistics(Principal principal) {
        try {
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                return RestBean.failure(404, "会员不存在");
            }
            
            Map<String, Object> statistics = memberService.getMemberStatistics(member.getMemberId());
            return RestBean.success(statistics);
        } catch (Exception e) {
            return RestBean.failure(500, "获取统计信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查是否有管理员权限
     */
    private boolean hasAdminRole(Principal principal) {
        // 这里可以根据实际的权限系统来实现
        // 暂时简单判断用户名是否为admin
        return "admin".equals(principal.getName());
    }
    
    // 注意：密码重置功能已整合到 AuthorizeController 中的 /api/auth/reset-password 接口
    // 该接口会同时处理会员表和原账户表的密码重置，保持向后兼容性
}