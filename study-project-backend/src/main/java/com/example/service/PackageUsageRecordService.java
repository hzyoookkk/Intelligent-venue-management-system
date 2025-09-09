package com.example.service;

import com.example.entity.PackageUsageRecord;
import java.util.List;
import java.util.Map;

/**
 * 套餐使用记录服务接口
 */
public interface PackageUsageRecordService {
    
    /**
     * 创建使用记录
     */
    PackageUsageRecord createUsageRecord(PackageUsageRecord record);
    
    /**
     * 根据ID获取使用记录
     */
    PackageUsageRecord getUsageRecordById(Integer usageRecordId);
    
    /**
     * 根据购买记录ID获取使用记录
     */
    List<PackageUsageRecord> getUsageRecordsByPurchaseRecordId(Integer purchaseRecordId);
    
    /**
     * 根据会员ID获取使用记录
     */
    List<PackageUsageRecord> getUsageRecordsByMemberId(Integer memberId);
    
    /**
     * 获取所有使用记录（管理员用）
     */
    List<PackageUsageRecord> getAllUsageRecords();
    
    /**
     * 更新使用记录状态
     */
    boolean updateUsageRecordStatus(Integer usageRecordId, String status);
    
    /**
     * 根据预约ID获取使用记录
     */
    PackageUsageRecord getUsageRecordByBookingId(Integer bookingId);
    
    /**
     * 获取会员使用统计
     */
    Map<String, Object> getMemberUsageStatistics(Integer memberId);
    
    /**
     * 获取场地使用统计
     */
    List<Map<String, Object>> getCourtUsageStatistics();
    
    /**
     * 获取时间段使用统计
     */
    List<Map<String, Object>> getHourlyUsageStatistics(String startDate, String endDate);
    
    /**
     * 获取每日使用统计
     */
    List<Map<String, Object>> getDailyUsageStatistics(String startDate, String endDate);
    
    /**
     * 获取会员最近的使用记录
     */
    List<PackageUsageRecord> getRecentUsageRecordsByMemberId(Integer memberId, Integer limit);
    
    /**
     * 检查时间冲突
     */
    boolean checkTimeConflict(String courtName, String startTime, String endTime);
    
    /**
     * 使用套餐进行预约
     */
    PackageUsageRecord usePackageForBooking(Integer purchaseRecordId, Integer bookingId, 
                                           Integer usedTime, String startTime, String endTime, 
                                           String courtName, String courtType, String remarks);
    
    /**
     * 完成使用记录
     */
    boolean completeUsageRecord(Integer usageRecordId);
    
    /**
     * 取消使用记录
     */
    boolean cancelUsageRecord(Integer usageRecordId, String reason);
}