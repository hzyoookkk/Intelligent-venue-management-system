package com.example.controller;

import com.example.entity.MemberLevel;
import com.example.entity.RestBean;
import com.example.service.MemberLevelService;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@Validated
@RequestMapping("/api/member-levels")
public class MemberLevelController {
    
    @Resource
    private MemberLevelService memberLevelService;
    
    /**
     * 创建会员等级（管理员功能）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> createMemberLevel(@RequestBody MemberLevel memberLevel) {
        try {
            String result = memberLevelService.createMemberLevel(memberLevel);
            if (result == null) {
                return RestBean.success("等级创建成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有启用的会员等级
     */
    @GetMapping("/active")
    public RestBean<Object> getActiveMemberLevels() {
        try {
            List<MemberLevel> levels = memberLevelService.getActiveMemberLevels();
            return RestBean.success(levels);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有会员等级（管理员功能）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getAllMemberLevels() {
        try {
            List<MemberLevel> levels = memberLevelService.getAllMemberLevels();
            return RestBean.success(levels);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取启用的会员等级（前端兼容性路由）
     */
    @GetMapping("/enabled")
    public RestBean<Object> getEnabledMemberLevels() {
        try {
            List<MemberLevel> levels = memberLevelService.getActiveMemberLevels();
            return RestBean.success(levels);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取升级历史（前端兼容性路由）
     */
    @GetMapping("/upgrade-history")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getUpgradeHistory() {
        try {
            List<Map<String, Object>> history = memberLevelService.getAllLevelUpgradeHistory();
            return RestBean.success(history);
        } catch (Exception e) {
            return RestBean.failure(500, "获取升级历史失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据等级名称获取会员等级
     */
    @GetMapping("/name/{levelName}")
    public RestBean<Object> getMemberLevelByName(@PathVariable String levelName) {
        try {
            MemberLevel level = memberLevelService.getMemberLevelByName(levelName);
            if (level == null) {
                return RestBean.failure(404, "等级不存在");
            }
            return RestBean.success(level);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据积分获取应该的会员等级
     */
    @GetMapping("/points/{points}")
    public RestBean<Object> getLevelByPoints(@PathVariable Integer points) {
        try {
            MemberLevel level = memberLevelService.getLevelByPoints(points);
            if (level == null) {
                return RestBean.failure(404, "未找到匹配的等级");
            }
            return RestBean.success(level);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取会员等级
     */
    @GetMapping("/{levelId}")
    public RestBean<Object> getMemberLevelById(@PathVariable Integer levelId) {
        try {
            MemberLevel level = memberLevelService.getMemberLevelById(levelId);
            if (level == null) {
                return RestBean.failure(404, "等级不存在");
            }
            return RestBean.success(level);
        } catch (Exception e) {
            return RestBean.failure(500, "获取等级信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新会员等级（管理员功能）
     */
    @PutMapping("/{levelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberLevel(
            @PathVariable Integer levelId,
            @RequestBody MemberLevel memberLevel) {
        try {
            memberLevel.setLevelId(levelId);
            String result = memberLevelService.updateMemberLevel(memberLevel);
            if (result == null) {
                return RestBean.success("等级更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除会员等级（管理员功能）
     */
    @DeleteMapping("/{levelId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> deleteMemberLevel(@PathVariable Integer levelId) {
        try {
            String result = memberLevelService.deleteMemberLevel(levelId);
            if (result == null) {
                return RestBean.success("等级删除成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 启用/禁用会员等级（管理员功能）
     */
    @PutMapping("/{levelId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> updateMemberLevelStatus(
            @PathVariable Integer levelId,
            @RequestParam("status") String status) {
        try {
            String result = memberLevelService.updateMemberLevelStatus(levelId, status);
            if (result == null) {
                return RestBean.success("状态更新成功");
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查并升级会员等级（管理员功能）
     */
    @PostMapping("/upgrade/{memberId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<String> checkAndUpgradeMemberLevel(
            @PathVariable Integer memberId,
            @RequestParam("points") Integer points) {
        try {
            String result = memberLevelService.checkAndUpgradeMemberLevel(memberId, points);
            if (result == null) {
                return RestBean.success("无需升级");
            } else if (result.contains("恭喜")) {
                return RestBean.success(result);
            } else {
                return RestBean.failure(400, result);
            }
        } catch (Exception e) {
            return RestBean.failure(500, "升级检查失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会员等级统计信息（管理员功能）
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getMemberLevelStatistics() {
        try {
            List<Map<String, Object>> statistics = memberLevelService.getMemberLevelStatistics();
            return RestBean.success(statistics);
        } catch (Exception e) {
            return RestBean.failure(500, "获取统计信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取会员的等级升级历史
     */
    @GetMapping("/history/{memberId}")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getMemberLevelHistory(@PathVariable Integer memberId) {
        try {
            List<Map<String, Object>> history = memberLevelService.getMemberLevelHistory(memberId);
            return RestBean.success(history);
        } catch (Exception e) {
            return RestBean.failure(500, "获取升级历史失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有等级升级历史（管理员功能）
     */
    @GetMapping("/history")
    @PreAuthorize("hasRole('ADMIN')")
    public RestBean<Object> getAllLevelUpgradeHistory() {
        try {
            List<Map<String, Object>> history = memberLevelService.getAllLevelUpgradeHistory();
            return RestBean.success(history);
        } catch (Exception e) {
            return RestBean.failure(500, "获取升级历史失败：" + e.getMessage());
        }
    }
}