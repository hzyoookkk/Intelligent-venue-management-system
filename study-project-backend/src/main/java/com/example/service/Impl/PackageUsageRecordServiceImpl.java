package com.example.service.Impl;

import com.example.entity.PackageUsageRecord;
import com.example.mapper.PackageUsageRecordMapper;
import com.example.service.PackageUsageRecordService;
import com.example.service.PackagePurchaseRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 套餐使用记录服务实现类
 */
@Service
public class PackageUsageRecordServiceImpl implements PackageUsageRecordService {
    
    @Resource
    private PackageUsageRecordMapper usageRecordMapper;
    
    @Resource
    private PackagePurchaseRecordService purchaseRecordService;
    
    @Override
    @Transactional
    public PackageUsageRecord createUsageRecord(PackageUsageRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("使用记录信息不能为空");
        }
        
        // 验证必填字段
        validateUsageRecord(record);
        
        // 检查时间冲突
        if (record.getCourtName() != null && record.getStartTime() != null && record.getEndTime() != null) {
            String startTimeStr = record.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String endTimeStr = record.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            
            if (checkTimeConflict(record.getCourtName(), startTimeStr, endTimeStr)) {
                throw new IllegalArgumentException("该时间段场地已被预约");
            }
        }
        
        // 设置默认值
        if (record.getStatus() == null) {
            record.setStatus("待使用");
        }
        if (record.getCreateTime() == null) {
            record.setCreateTime(LocalDateTime.now());
        }
        
        int result = usageRecordMapper.createUsageRecord(record);
        if (result > 0) {
            return getUsageRecordById(record.getUsageRecordId());
        } else {
            throw new RuntimeException("创建使用记录失败");
        }
    }
    
    @Override
    public PackageUsageRecord getUsageRecordById(Integer usageRecordId) {
        if (usageRecordId == null || usageRecordId <= 0) {
            return null;
        }
        return usageRecordMapper.findUsageRecordById(usageRecordId);
    }
    
    @Override
    public List<PackageUsageRecord> getUsageRecordsByPurchaseRecordId(Integer purchaseRecordId) {
        if (purchaseRecordId == null || purchaseRecordId <= 0) {
            return null;
        }
        return usageRecordMapper.findUsageRecordsByPurchaseRecordId(purchaseRecordId);
    }
    
    @Override
    public List<PackageUsageRecord> getUsageRecordsByMemberId(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        return usageRecordMapper.findUsageRecordsByMemberId(memberId);
    }
    
    @Override
    public List<PackageUsageRecord> getAllUsageRecords() {
        return usageRecordMapper.findAllUsageRecords();
    }
    
    @Override
    public boolean updateUsageRecordStatus(Integer usageRecordId, String status) {
        if (usageRecordId == null || status == null) {
            return false;
        }
        
        // 验证状态值（支持中英文状态）
        if (!"pending".equals(status) && !"using".equals(status) && 
            !"completed".equals(status) && !"cancelled".equals(status) &&
            !"待使用".equals(status) && !"使用中".equals(status) && 
            !"已完成".equals(status) && !"已取消".equals(status)) {
            throw new IllegalArgumentException("状态值无效");
        }
        
        return usageRecordMapper.updateUsageRecordStatus(usageRecordId, status) > 0;
    }
    
    @Override
    public PackageUsageRecord getUsageRecordByBookingId(Integer bookingId) {
        if (bookingId == null || bookingId <= 0) {
            return null;
        }
        return usageRecordMapper.findUsageRecordByBookingId(bookingId);
    }
    
    @Override
    public Map<String, Object> getMemberUsageStatistics(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        return usageRecordMapper.getMemberUsageStatistics(memberId);
    }
    
    @Override
    public List<Map<String, Object>> getCourtUsageStatistics() {
        return usageRecordMapper.getCourtUsageStatistics();
    }
    
    @Override
    public List<Map<String, Object>> getHourlyUsageStatistics(String startDate, String endDate) {
        if (startDate == null || endDate == null) {
            // 默认查询最近7天
            LocalDateTime now = LocalDateTime.now();
            endDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            startDate = now.minusDays(7).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return usageRecordMapper.getHourlyUsageStatistics(startDate, endDate);
    }
    
    @Override
    public List<Map<String, Object>> getDailyUsageStatistics(String startDate, String endDate) {
        if (startDate == null || endDate == null) {
            // 默认查询最近30天
            LocalDateTime now = LocalDateTime.now();
            endDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            startDate = now.minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return usageRecordMapper.getDailyUsageStatistics(startDate, endDate);
    }
    
    @Override
    public List<PackageUsageRecord> getRecentUsageRecordsByMemberId(Integer memberId, Integer limit) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return usageRecordMapper.getRecentUsageRecordsByMemberId(memberId, limit);
    }
    
    @Override
    public boolean checkTimeConflict(String courtName, String startTime, String endTime) {
        if (courtName == null || startTime == null || endTime == null) {
            return false;
        }
        return usageRecordMapper.checkTimeConflict(courtName, startTime, endTime) > 0;
    }
    
    @Override
    @Transactional
    public PackageUsageRecord usePackageForBooking(Integer purchaseRecordId, Integer bookingId, 
                                                   Integer usedTime, String startTime, String endTime, 
                                                   String courtName, String courtType, String remarks) {
        // 验证套餐是否可用
        if (!purchaseRecordService.validatePackageAvailability(purchaseRecordId, usedTime)) {
            throw new IllegalArgumentException("套餐不可用或剩余时长不足");
        }
        
        // 解析时间字符串
        LocalDateTime startDateTime = LocalDateTime.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endDateTime = LocalDateTime.parse(endTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // 检查时间冲突
        if (checkTimeConflict(courtName, startTime, endTime)) {
            throw new IllegalArgumentException("该时间段场地已被预约");
        }
        
        // 创建使用记录
        PackageUsageRecord record = new PackageUsageRecord();
        record.setPurchaseRecordId(purchaseRecordId);
        record.setBookingId(bookingId);
        record.setUsedTime(usedTime);
        record.setStartTime(startDateTime);
        record.setEndTime(endDateTime);
        record.setCourtName(courtName);
        record.setCourtType(courtType);
        record.setStatus("待使用");
        record.setRemarks(remarks);
        record.setCreateTime(LocalDateTime.now());
        
        // 保存使用记录
        int result = usageRecordMapper.createUsageRecord(record);
        if (result <= 0) {
            throw new RuntimeException("创建使用记录失败");
        }
        
        // 更新套餐已使用时长
        boolean updateResult = purchaseRecordService.usePackageTime(purchaseRecordId, usedTime);
        if (!updateResult) {
            throw new RuntimeException("更新套餐使用时长失败");
        }
        
        return getUsageRecordById(record.getUsageRecordId());
    }
    
    @Override
    @Transactional
    public boolean completeUsageRecord(Integer usageRecordId) {
        if (usageRecordId == null || usageRecordId <= 0) {
            return false;
        }
        
        PackageUsageRecord record = getUsageRecordById(usageRecordId);
        if (record == null) {
            return false;
        }
        
        // 只有待使用或使用中状态的记录可以完成
        if (!"pending".equals(record.getStatus()) && !"using".equals(record.getStatus()) &&
            !"待使用".equals(record.getStatus()) && !"使用中".equals(record.getStatus())) {
            return false;
        }
        
        return updateUsageRecordStatus(usageRecordId, "已完成");
    }
    
    @Override
    @Transactional
    public boolean cancelUsageRecord(Integer usageRecordId, String reason) {
        if (usageRecordId == null || usageRecordId <= 0) {
            return false;
        }
        
        PackageUsageRecord record = getUsageRecordById(usageRecordId);
        if (record == null) {
            return false;
        }
        
        // 只有待使用状态的记录可以取消
        if (!"pending".equals(record.getStatus()) && !"待使用".equals(record.getStatus())) {
            return false;
        }
        
        // 更新状态为取消
        boolean statusUpdated = updateUsageRecordStatus(usageRecordId, "已取消");
        if (!statusUpdated) {
            return false;
        }
        
        // 退还套餐时长
        boolean timeRefunded = purchaseRecordService.usePackageTime(record.getPurchaseRecordId(), -record.getUsedTime());
        if (!timeRefunded) {
            // 如果退还时长失败，回滚状态更新
            String originalStatus = "pending".equals(record.getStatus()) ? "pending" : "待使用";
            updateUsageRecordStatus(usageRecordId, originalStatus);
            return false;
        }
        
        return true;
    }
    
    /**
     * 验证使用记录信息
     */
    private void validateUsageRecord(PackageUsageRecord record) {
        if (record.getPurchaseRecordId() == null) {
            throw new IllegalArgumentException("购买记录ID不能为空");
        }
        
        if (record.getUsedTime() == null || record.getUsedTime() <= 0) {
            throw new IllegalArgumentException("使用时长必须大于0");
        }
        
        if (record.getStartTime() == null) {
            throw new IllegalArgumentException("开始时间不能为空");
        }
        
        if (record.getEndTime() == null) {
            throw new IllegalArgumentException("结束时间不能为空");
        }
        
        if (record.getStartTime().isAfter(record.getEndTime())) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }
    }
}