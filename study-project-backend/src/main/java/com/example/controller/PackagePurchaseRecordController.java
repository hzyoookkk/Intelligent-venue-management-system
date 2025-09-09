package com.example.controller;

import com.example.entity.PackagePurchaseRecord;
import com.example.service.PackagePurchaseRecordService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐购买记录控制器
 */
@RestController
@RequestMapping("/api/package-purchases")
public class PackagePurchaseRecordController {
    
    @Resource
    private PackagePurchaseRecordService packagePurchaseRecordService;
    
    /**
     * 购买套餐
     */
    @PostMapping
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> purchasePackage(@RequestBody Map<String, Object> request,
                                                               Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer packageId = (Integer) request.get("packageId");
            Integer memberId = (Integer) request.get("memberId");
            String paymentMethod = (String) request.get("paymentMethod");
            String remark = (String) request.get("remark");
            
            PackagePurchaseRecord record = packagePurchaseRecordService.purchasePackage(
                packageId, memberId, paymentMethod, remark);
            
            response.put("success", true);
            response.put("message", "套餐购买成功");
            response.put("data", record);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据ID获取购买记录
     */
    @GetMapping("/{recordId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPurchaseRecordById(@PathVariable Integer recordId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PackagePurchaseRecord record = packagePurchaseRecordService.getPurchaseRecordById(recordId);
            if (record != null) {
                response.put("success", true);
                response.put("data", record);
            } else {
                response.put("success", false);
                response.put("message", "购买记录不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据会员ID获取购买记录
     */
    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPurchaseRecordsByMemberId(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getPurchaseRecordsByMemberId(memberId);
            response.put("success", true);
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据套餐ID获取购买记录（管理员）
     */
    @GetMapping("/package/{packageId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPurchaseRecordsByPackageId(@PathVariable Integer packageId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getPurchaseRecordsByPackageId(packageId);
            response.put("success", true);
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取会员有效套餐
     */
    @GetMapping("/member/{memberId}/valid")
    public ResponseEntity<Map<String, Object>> getValidPackagesByMemberId(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getActivePurchaseRecordsByMemberId(memberId);
            response.put("success", true);
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 测试接口：获取会员购买记录（无权限验证）
     */
    @GetMapping("/test/member/{memberId}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<Map<String, Object>> testGetPurchaseRecordsByMemberId(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getPurchaseRecordsByMemberId(memberId);
            response.put("success", true);
            response.put("data", records);
            response.put("count", records != null ? records.size() : 0);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据订单号获取购买记录
     */
    @GetMapping("/order/{orderNumber}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPurchaseRecordByOrderNumber(@PathVariable String orderNumber) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PackagePurchaseRecord record = packagePurchaseRecordService.getPurchaseRecordByOrderNumber(orderNumber);
            if (record != null) {
                response.put("success", true);
                response.put("data", record);
            } else {
                response.put("success", false);
                response.put("message", "订单不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取所有购买记录（管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllPurchaseRecords() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getAllPurchaseRecords();
            response.put("success", true);
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新购买记录状态（管理员）
     */
    @PutMapping("/{recordId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updatePurchaseRecordStatus(@PathVariable Integer recordId,
                                                                          @RequestParam String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packagePurchaseRecordService.updatePurchaseRecordStatus(recordId, status);
            if (success) {
                response.put("success", true);
                response.put("message", "状态更新成功");
            } else {
                response.put("success", false);
                response.put("message", "状态更新失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 使用套餐时长
     */
    @PutMapping("/{recordId}/use-duration")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> usePackageDuration(@PathVariable Integer recordId,
                                                                 @RequestParam Integer duration) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packagePurchaseRecordService.usePackageTime(recordId, duration);
            if (success) {
                response.put("success", true);
                response.put("message", "套餐时长使用成功");
            } else {
                response.put("success", false);
                response.put("message", "套餐时长使用失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取会员套餐使用统计
     */
    @GetMapping("/statistics/member-usage/{memberId}")
    public ResponseEntity<Map<String, Object>> getMemberPackageUsageStatistics(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> statistics = packagePurchaseRecordService.getMemberPackageUsageStats(memberId);
            response.put("success", true);
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取套餐销售统计（管理员）
     */
    @GetMapping("/statistics/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPackageSalesStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> statistics = packagePurchaseRecordService.getPackageSalesStatistics(null, null);
            response.put("success", true);
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取会员可用套餐时长
     */
    @GetMapping("/member/{memberId}/available-duration")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMemberAvailablePackageDuration(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer duration = packagePurchaseRecordService.getAvailableHoursByMemberId(memberId);
            response.put("success", true);
            response.put("data", duration);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取即将过期的套餐
     */
    @GetMapping("/expiring")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getExpiringPackages(@RequestParam(defaultValue = "7") Integer days) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackagePurchaseRecord> records = packagePurchaseRecordService.getExpiringPackages();
            response.put("success", true);
            response.put("data", records);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 自动更新过期和用完的套餐状态（管理员）
     */
    @PostMapping("/auto-update-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> autoUpdateExpiredAndUsedUpPackages() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            int updatedCount = packagePurchaseRecordService.updateExpiredPackages() + packagePurchaseRecordService.updateUsedUpPackages();
            response.put("success", true);
            response.put("message", "自动更新完成");
            response.put("updatedCount", updatedCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 验证套餐可用性
     */
    @GetMapping("/{recordId}/validate")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> validatePackageAvailability(@PathVariable Integer recordId,
                                                                           @RequestParam Integer duration) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isValid = packagePurchaseRecordService.validatePackageAvailability(recordId, duration);
            response.put("success", true);
            response.put("valid", isValid);
            response.put("message", isValid ? "套餐可用" : "套餐不可用或时长不足");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("valid", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}