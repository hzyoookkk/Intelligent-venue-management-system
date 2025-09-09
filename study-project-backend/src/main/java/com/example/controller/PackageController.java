package com.example.controller;

import com.example.entity.Package;
import com.example.entity.Member;
import com.example.entity.PackagePurchaseRecord;
import com.example.service.PackageService;
import com.example.service.MemberService;
import com.example.service.PackagePurchaseRecordService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐管理控制器
 */
@RestController
@RequestMapping("/api/packages")
public class PackageController {
    
    @Resource
    private PackageService packageService;
    
    @Resource
    private MemberService memberService;
    
    @Resource
    private PackagePurchaseRecordService packagePurchaseRecordService;
    
    /**
     * 创建套餐（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createPackage(@RequestBody Package pkg, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 设置创建者ID（这里简化处理，实际应该从用户信息中获取）
            pkg.setCreatorId(1);
            
            Package createdPackage = packageService.createPackage(pkg);
            response.put("success", true);
            response.put("message", "套餐创建成功");
            response.put("data", createdPackage);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取所有套餐
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPackages() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Package> packages = packageService.getAllPackages();
            response.put("success", true);
            response.put("data", packages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取在售套餐
     */
    @GetMapping("/on-sale")
    public ResponseEntity<Map<String, Object>> getOnSalePackages() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Package> packages = packageService.getOnSalePackages();
            response.put("success", true);
            response.put("data", packages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据会员等级获取可购买套餐
     */
    @GetMapping("/by-member-level/{memberLevel}")
    public ResponseEntity<Map<String, Object>> getPackagesByMemberLevel(@PathVariable String memberLevel) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Package> packages = packageService.getPackagesByMemberLevel(memberLevel);
            response.put("success", true);
            response.put("data", packages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据ID获取套餐详情
     */
    @GetMapping("/{packageId}")
    public ResponseEntity<Map<String, Object>> getPackageById(@PathVariable Integer packageId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Package pkg = packageService.getPackageById(packageId);
            if (pkg != null) {
                response.put("success", true);
                response.put("data", pkg);
            } else {
                response.put("success", false);
                response.put("message", "套餐不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新套餐（管理员）
     */
    @PutMapping("/{packageId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updatePackage(@PathVariable Integer packageId, 
                                                            @RequestBody Package pkg) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            pkg.setPackageId(packageId);
            Package updatedPackage = packageService.updatePackage(pkg);
            response.put("success", true);
            response.put("message", "套餐更新成功");
            response.put("data", updatedPackage);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新套餐状态（管理员）
     */
    @PutMapping("/{packageId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updatePackageStatus(@PathVariable Integer packageId, 
                                                                  @RequestParam String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packageService.updatePackageStatus(packageId, status);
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
     * 删除套餐（管理员）
     */
    @DeleteMapping("/{packageId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deletePackage(@PathVariable Integer packageId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packageService.deletePackage(packageId);
            if (success) {
                response.put("success", true);
                response.put("message", "套餐删除成功");
            } else {
                response.put("success", false);
                response.put("message", "套餐删除失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取套餐统计信息（管理员）
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPackageStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> statistics = packageService.getPackageStatistics();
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
     * 根据价格范围查询套餐
     */
    @GetMapping("/by-price-range")
    public ResponseEntity<Map<String, Object>> getPackagesByPriceRange(@RequestParam(required = false) Double minPrice,
                                                                       @RequestParam(required = false) Double maxPrice) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Package> packages = packageService.getPackagesByPriceRange(minPrice, maxPrice);
            response.put("success", true);
            response.put("data", packages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取热门套餐
     */
    @GetMapping("/popular")
    public ResponseEntity<Map<String, Object>> getPopularPackages(@RequestParam(defaultValue = "5") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> packages = packageService.getPopularPackages(limit);
            response.put("success", true);
            response.put("data", packages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取会员可用套餐
     */
    @GetMapping("/member/{memberId}/available")
    public ResponseEntity<Map<String, Object>> getAvailablePackagesForMember(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 获取会员信息以确定等级
            Member member = memberService.getMemberById(memberId);
            if (member == null) {
                response.put("success", false);
                response.put("message", "会员不存在");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 获取会员可购买的套餐
            List<Package> packages = packageService.getPackagesByMemberLevel(member.getLevel());
            
            // 获取会员已购买的有效套餐
            List<PackagePurchaseRecord> purchasedPackages = packagePurchaseRecordService.getActivePurchaseRecordsByMemberId(memberId);
            
            // 为每个套餐添加剩余时长信息
            List<Map<String, Object>> availablePackages = new ArrayList<>();
            for (PackagePurchaseRecord record : purchasedPackages) {
                Map<String, Object> packageInfo = new HashMap<>();
                Package pkg = packageService.getPackageById(record.getPackageId());
                if (pkg != null) {
                    packageInfo.put("packageId", pkg.getPackageId());
                    packageInfo.put("name", pkg.getName());
                    packageInfo.put("description", pkg.getDescription());
                    packageInfo.put("price", pkg.getPrice());
                    packageInfo.put("duration", pkg.getDuration());
                    packageInfo.put("remainingHours", record.getTotalDuration() - record.getUsedDuration());
                    packageInfo.put("expirationTime", record.getExpirationTime());
                    packageInfo.put("purchaseRecordId", record.getPurchaseRecordId());
                    availablePackages.add(packageInfo);
                }
            }
            
            response.put("success", true);
            response.put("data", availablePackages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 计算套餐价格（考虑会员折扣）
     */
    @GetMapping("/{packageId}/calculate-price/{memberId}")
    public ResponseEntity<Map<String, Object>> calculatePackagePrice(@PathVariable Integer packageId,
                                                                    @PathVariable Integer memberId) {
        try {
            Map<String, Object> result = packageService.calculatePackagePrice(packageId, memberId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 验证套餐购买资格
     */
    @GetMapping("/{packageId}/validate-eligibility/{memberId}")
    public ResponseEntity<Map<String, Object>> validatePurchaseEligibility(@PathVariable Integer packageId,
                                                                           @PathVariable Integer memberId) {
        try {
            Map<String, Object> result = packageService.validatePurchaseEligibility(packageId, memberId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("eligible", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}