package com.example.controller;

import com.example.entity.PackageUsageRecord;
import com.example.service.PackageUsageRecordService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐使用记录控制器
 */
@RestController
@RequestMapping("/api/package-usage")
public class PackageUsageRecordController {
    
    @Resource
    private PackageUsageRecordService packageUsageRecordService;
    
    /**
     * 创建使用记录
     */
    @PostMapping
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createUsageRecord(@RequestBody PackageUsageRecord record,
                                                                Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PackageUsageRecord createdRecord = packageUsageRecordService.createUsageRecord(record);
            response.put("success", true);
            response.put("message", "使用记录创建成功");
            response.put("data", createdRecord);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据ID获取使用记录
     */
    @GetMapping("/{recordId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUsageRecordById(@PathVariable Integer recordId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PackageUsageRecord record = packageUsageRecordService.getUsageRecordById(recordId);
            if (record != null) {
                response.put("success", true);
                response.put("data", record);
            } else {
                response.put("success", false);
                response.put("message", "使用记录不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 根据购买记录ID获取使用记录
     */
    @GetMapping("/purchase/{purchaseRecordId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUsageRecordsByPurchaseRecordId(@PathVariable Integer purchaseRecordId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> records = packageUsageRecordService.getUsageRecordsByPurchaseRecordId(purchaseRecordId);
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
     * 根据会员ID获取使用记录
     */
    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUsageRecordsByMemberId(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> records = packageUsageRecordService.getUsageRecordsByMemberId(memberId);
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
     * 获取所有使用记录（管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllUsageRecords() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> records = packageUsageRecordService.getAllUsageRecords();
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
     * 获取所有使用记录（分页）
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllUsageRecordsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> allRecords = packageUsageRecordService.getAllUsageRecords();
            
            // 简单的分页处理
            int start = page * size;
            int end = Math.min(start + size, allRecords.size());
            List<PackageUsageRecord> paginatedRecords = allRecords.subList(start, end);
            
            response.put("success", true);
            response.put("data", paginatedRecords);
            response.put("total", allRecords.size());
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 获取整体使用统计
     */
    @GetMapping("/statistics/overall")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOverallUsageStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> allRecords = packageUsageRecordService.getAllUsageRecords();
            
            // 计算整体统计
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalUsageRecords", allRecords.size());
            
            long completedCount = allRecords.stream()
                .filter(record -> "completed".equals(record.getStatus()))
                .count();
            statistics.put("completedUsageRecords", completedCount);
            
            long activeCount = allRecords.stream()
                .filter(record -> "active".equals(record.getStatus()))
                .count();
            statistics.put("activeUsageRecords", activeCount);
            
            long cancelledCount = allRecords.stream()
                .filter(record -> "cancelled".equals(record.getStatus()))
                .count();
            statistics.put("cancelledUsageRecords", cancelledCount);
            
            int totalUsedTime = allRecords.stream()
                .mapToInt(record -> record.getUsedTime() != null ? record.getUsedTime() : 0)
                .sum();
            statistics.put("totalUsedTime", totalUsedTime);
            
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
     * 根据预约ID获取使用记录
     */
    @GetMapping("/reservation/{reservationId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUsageRecordByReservationId(@PathVariable Integer reservationId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PackageUsageRecord record = packageUsageRecordService.getUsageRecordByBookingId(reservationId);
            if (record != null) {
                response.put("success", true);
                response.put("data", record);
            } else {
                response.put("success", false);
                response.put("message", "使用记录不存在");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 更新使用记录状态
     */
    @PutMapping("/{recordId}/status")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateUsageRecordStatus(@PathVariable Integer recordId,
                                                                      @RequestParam String status) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packageUsageRecordService.updateUsageRecordStatus(recordId, status);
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
     * 获取会员使用统计
     */
    @GetMapping("/statistics/member/{memberId}")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMemberUsageStatistics(@PathVariable Integer memberId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Map<String, Object> statistics = packageUsageRecordService.getMemberUsageStatistics(memberId);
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
     * 获取场地使用统计（管理员）
     */
    @GetMapping("/statistics/venue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getVenueUsageStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> statistics = packageUsageRecordService.getCourtUsageStatistics();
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
     * 获取时间段使用统计（管理员）
     */
    @GetMapping("/statistics/time-period")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getTimePeriodUsageStatistics() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> statistics = packageUsageRecordService.getHourlyUsageStatistics(null, null);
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
     * 获取每日使用统计（管理员）
     */
    @GetMapping("/statistics/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDailyUsageStatistics(@RequestParam(required = false) String startDate,
                                                                       @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Map<String, Object>> statistics = packageUsageRecordService.getDailyUsageStatistics(startDate, endDate);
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
     * 获取会员最近使用记录
     */
    @GetMapping("/member/{memberId}/recent")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getMemberRecentUsageRecords(@PathVariable Integer memberId,
                                                                          @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<PackageUsageRecord> records = packageUsageRecordService.getRecentUsageRecordsByMemberId(memberId, limit);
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
     * 检查时间冲突
     */
    @PostMapping("/check-conflict")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> checkTimeConflict(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer memberId = (Integer) request.get("memberId");
            String startTimeStr = (String) request.get("startTime");
            String endTimeStr = (String) request.get("endTime");
            
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr);
            
            boolean hasConflict = packageUsageRecordService.checkTimeConflict("场地名称", startTimeStr, endTimeStr);
            response.put("success", true);
            response.put("hasConflict", hasConflict);
            response.put("message", hasConflict ? "时间冲突" : "时间可用");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 使用套餐进行预约
     */
    @PostMapping("/use-for-booking")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> usePackageForBooking(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Integer purchaseRecordId = (Integer) request.get("purchaseRecordId");
            Integer bookingId = (Integer) request.get("bookingId");
            Integer usedTime = (Integer) request.get("usedTime");
            String courtName = (String) request.get("courtName");
            String courtType = (String) request.get("courtType");
            String startTimeStr = (String) request.get("startTime");
            String endTimeStr = (String) request.get("endTime");
            String remarks = (String) request.get("remarks");
            
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr);
            
            PackageUsageRecord record = packageUsageRecordService.usePackageForBooking(
                purchaseRecordId, bookingId, usedTime, startTimeStr, endTimeStr, courtName, courtType, remarks);
            
            response.put("success", true);
            response.put("message", "套餐使用成功");
            response.put("data", record);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 完成使用记录
     */
    @PutMapping("/{recordId}/complete")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> completeUsageRecord(@PathVariable Integer recordId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packageUsageRecordService.completeUsageRecord(recordId);
            if (success) {
                response.put("success", true);
                response.put("message", "使用记录完成");
            } else {
                response.put("success", false);
                response.put("message", "操作失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 取消使用记录
     */
    @PutMapping("/{recordId}/cancel")
    @PreAuthorize("hasRole('MEMBER') or hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> cancelUsageRecord(@PathVariable Integer recordId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = packageUsageRecordService.cancelUsageRecord(recordId, "用户取消");
            if (success) {
                response.put("success", true);
                response.put("message", "使用记录已取消");
            } else {
                response.put("success", false);
                response.put("message", "操作失败");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}