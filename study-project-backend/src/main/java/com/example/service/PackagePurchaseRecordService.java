package com.example.service;

import com.example.entity.PackagePurchaseRecord;
import java.util.List;
import java.util.Map;

/**
 * 套餐购买记录服务接口
 */
public interface PackagePurchaseRecordService {
    
    /**
     * 购买套餐
     */
    PackagePurchaseRecord purchasePackage(Integer packageId, Integer memberId, String paymentMethod, String remarks);
    
    /**
     * 根据ID获取购买记录
     */
    PackagePurchaseRecord getPurchaseRecordById(Integer purchaseRecordId);
    
    /**
     * 获取会员的购买记录
     */
    List<PackagePurchaseRecord> getPurchaseRecordsByMemberId(Integer memberId);
    
    /**
     * 获取会员的有效套餐
     */
    List<PackagePurchaseRecord> getActivePurchaseRecordsByMemberId(Integer memberId);
    
    /**
     * 获取所有购买记录（管理员用）
     */
    List<PackagePurchaseRecord> getAllPurchaseRecords();
    
    /**
     * 根据套餐ID获取购买记录
     */
    List<PackagePurchaseRecord> getPurchaseRecordsByPackageId(Integer packageId);
    
    /**
     * 更新购买记录状态
     */
    boolean updatePurchaseRecordStatus(Integer purchaseRecordId, String status);
    
    /**
     * 使用套餐时长
     */
    boolean usePackageTime(Integer purchaseRecordId, Integer usedTime);
    
    /**
     * 根据订单号获取购买记录
     */
    PackagePurchaseRecord getPurchaseRecordByOrderNumber(String orderNumber);
    
    /**
     * 获取会员套餐使用统计
     */
    Map<String, Object> getMemberPackageUsageStats(Integer memberId);
    
    /**
     * 获取套餐销售统计
     */
    List<Map<String, Object>> getPackageSalesStatistics(String startDate, String endDate);
    
    /**
     * 获取会员可用的套餐时长
     */
    Integer getAvailableHoursByMemberId(Integer memberId);
    
    /**
     * 获取即将过期的套餐
     */
    List<PackagePurchaseRecord> getExpiringPackages();
    
    /**
     * 自动更新过期套餐状态
     */
    int updateExpiredPackages();
    
    /**
     * 自动更新用完的套餐状态
     */
    int updateUsedUpPackages();
    
    /**
     * 生成订单号
     */
    String generateOrderNumber();
    
    /**
     * 验证套餐是否可用
     */
    boolean validatePackageAvailability(Integer purchaseRecordId, Integer requiredTime);
}