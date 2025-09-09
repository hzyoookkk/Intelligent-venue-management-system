package com.example.mapper;

import com.example.entity.PackagePurchaseRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 套餐购买记录数据访问层
 */
@Mapper
public interface PackagePurchaseRecordMapper {
    
    /**
     * 创建购买记录
     */
    @Insert("INSERT INTO package_purchase_records (packageId, memberId, expirationTime, " +
            "totalDuration, actualPrice, originalPrice, discountRate, paymentMethod, orderNumber, remarks) " +
            "VALUES (#{packageId}, #{memberId}, #{expirationTime}, #{totalDuration}, " +
            "#{actualPrice}, #{originalPrice}, #{discountRate}, #{paymentMethod}, #{orderNumber}, #{remarks})")
    @Options(useGeneratedKeys = true, keyProperty = "purchaseRecordId")
    int createPurchaseRecord(PackagePurchaseRecord record);
    
    /**
     * 根据ID查询购买记录
     */
    @Select("SELECT ppr.*, p.name as packageName, p.description as packageDescription, " +
            "m.username, m.level as memberLevel " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "WHERE ppr.purchaseRecordId = #{purchaseRecordId}")
    PackagePurchaseRecord findPurchaseRecordById(@Param("purchaseRecordId") Integer purchaseRecordId);
    
    /**
     * 查询会员的购买记录
     */
    @Select("SELECT ppr.*, p.name as packageName, p.description as packageDescription " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "WHERE ppr.memberId = #{memberId} " +
            "ORDER BY ppr.purchaseTime DESC")
    List<PackagePurchaseRecord> findPurchaseRecordsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 查询会员的有效套餐
     */
    @Select("SELECT ppr.*, p.name as packageName, p.description as packageDescription " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "WHERE ppr.memberId = #{memberId} AND (ppr.status = 'active' OR ppr.status = '有效') " +
            "AND ppr.expirationTime > NOW() AND ppr.usedDuration < ppr.totalDuration " +
            "ORDER BY ppr.expirationTime ASC")
    List<PackagePurchaseRecord> findActivePurchaseRecordsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 查询所有购买记录（管理员用）
     */
    @Select("SELECT ppr.*, p.name as packageName, m.username " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "ORDER BY ppr.purchaseTime DESC")
    List<PackagePurchaseRecord> findAllPurchaseRecords();
    
    /**
     * 根据套餐ID查询购买记录
     */
    @Select("SELECT ppr.*, m.username " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "WHERE ppr.packageId = #{packageId} " +
            "ORDER BY ppr.purchaseTime DESC")
    List<PackagePurchaseRecord> findPurchaseRecordsByPackageId(@Param("packageId") Integer packageId);
    
    /**
     * 更新购买记录状态
     */
    @Update("UPDATE package_purchase_records SET status = #{status} WHERE purchaseRecordId = #{purchaseRecordId}")
    int updatePurchaseRecordStatus(@Param("purchaseRecordId") Integer purchaseRecordId, @Param("status") String status);
    
    /**
     * 更新已使用时长
     */
    @Update("UPDATE package_purchase_records SET usedDuration = usedDuration + #{usedTime} " +
            "WHERE purchaseRecordId = #{purchaseRecordId}")
    int updateUsedDuration(@Param("purchaseRecordId") Integer purchaseRecordId, @Param("usedTime") Integer usedTime);
    
    /**
     * 根据订单号查询购买记录
     */
    @Select("SELECT * FROM package_purchase_records WHERE orderNumber = #{orderNumber}")
    PackagePurchaseRecord findPurchaseRecordByOrderNumber(@Param("orderNumber") String orderNumber);
    
    /**
     * 获取会员套餐使用统计
     */
    @Select("SELECT * FROM member_package_usage WHERE memberId = #{memberId}")
    Map<String, Object> getMemberPackageUsageStats(@Param("memberId") Integer memberId);
    
    /**
     * 获取套餐销售统计（按时间范围）
     */
    @Select("SELECT DATE(purchaseTime) as purchaseDate, COUNT(*) as dailyCount, " +
            "SUM(actualPrice) as dailyRevenue " +
            "FROM package_purchase_records " +
            "WHERE purchaseTime BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE(purchaseTime) " +
            "ORDER BY purchaseDate DESC")
    List<Map<String, Object>> getPackageSalesStatistics(@Param("startDate") String startDate, 
                                                        @Param("endDate") String endDate);
    
    /**
     * 检查会员是否有可用的套餐时长
     */
    @Select("SELECT SUM(totalDuration - usedDuration) as availableHours " +
            "FROM package_purchase_records " +
            "WHERE memberId = #{memberId} AND (status = 'active' OR status = '有效') " +
            "AND expirationTime > NOW() AND usedDuration < totalDuration")
    Integer getAvailableHoursByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 获取即将过期的套餐（7天内过期）
     */
    @Select("SELECT ppr.*, p.name as packageName, m.username " +
            "FROM package_purchase_records ppr " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "WHERE (ppr.status = 'active' OR ppr.status = '有效') " +
            "AND ppr.expirationTime BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 7 DAY) " +
            "ORDER BY ppr.expirationTime ASC")
    List<PackagePurchaseRecord> getExpiringPackages();
    
    /**
     * 自动更新过期套餐状态
     */
    @Update("UPDATE package_purchase_records SET status = 'expired' " +
            "WHERE (status = 'active' OR status = '有效') AND expirationTime < NOW()")
    int updateExpiredPackages();
    
    /**
     * 自动更新用完的套餐状态
     */
    @Update("UPDATE package_purchase_records SET status = 'used' " +
            "WHERE (status = 'active' OR status = '有效') AND usedDuration >= totalDuration")
    int updateUsedUpPackages();
}