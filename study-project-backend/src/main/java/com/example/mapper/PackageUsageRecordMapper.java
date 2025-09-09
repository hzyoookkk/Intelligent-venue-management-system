package com.example.mapper;

import com.example.entity.PackageUsageRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 套餐使用记录数据访问层
 */
@Mapper
public interface PackageUsageRecordMapper {
    
    /**
     * 创建使用记录
     */
    @Insert("INSERT INTO package_usage_records (purchaseRecordId, bookingId, usedTime, " +
            "startTime, endTime, courtName, courtType, status, remarks) " +
            "VALUES (#{purchaseRecordId}, #{bookingId}, #{usedTime}, #{startTime}, " +
            "#{endTime}, #{courtName}, #{courtType}, #{status}, #{remarks})")
    @Options(useGeneratedKeys = true, keyProperty = "usageRecordId")
    int createUsageRecord(PackageUsageRecord record);
    
    /**
     * 根据ID查询使用记录
     */
    @Select("SELECT pur.*, ppr.packageId, p.name as packageName, m.username " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "WHERE pur.usageRecordId = #{usageRecordId}")
    PackageUsageRecord findUsageRecordById(@Param("usageRecordId") Integer usageRecordId);
    
    /**
     * 根据购买记录ID查询使用记录
     */
    @Select("SELECT * FROM package_usage_records " +
            "WHERE purchaseRecordId = #{purchaseRecordId} " +
            "ORDER BY createTime DESC")
    List<PackageUsageRecord> findUsageRecordsByPurchaseRecordId(@Param("purchaseRecordId") Integer purchaseRecordId);
    
    /**
     * 根据会员ID查询使用记录
     */
    @Select("SELECT pur.*, ppr.packageId, p.name as packageName " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "WHERE ppr.memberId = #{memberId} " +
            "ORDER BY pur.createTime DESC")
    List<PackageUsageRecord> findUsageRecordsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 查询所有使用记录（管理员用）
     */
    @Select("SELECT pur.*, ppr.packageId, p.name as packageName, m.username " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "LEFT JOIN members m ON ppr.memberId = m.memberId " +
            "ORDER BY pur.createTime DESC")
    List<PackageUsageRecord> findAllUsageRecords();
    
    /**
     * 更新使用记录状态
     */
    @Update("UPDATE package_usage_records SET status = #{status} WHERE usageRecordId = #{usageRecordId}")
    int updateUsageRecordStatus(@Param("usageRecordId") Integer usageRecordId, @Param("status") String status);
    
    /**
     * 根据预约ID查询使用记录
     */
    @Select("SELECT * FROM package_usage_records WHERE bookingId = #{bookingId}")
    PackageUsageRecord findUsageRecordByBookingId(@Param("bookingId") Integer bookingId);
    
    /**
     * 获取会员使用统计
     */
    @Select("SELECT " +
            "COUNT(*) as totalUsageCount, " +
            "SUM(usedTime) as totalUsedHours, " +
            "COUNT(DISTINCT courtType) as usedCourtTypes, " +
            "AVG(usedTime) as avgUsageTime " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "WHERE ppr.memberId = #{memberId} AND (pur.status = 'completed' OR pur.status = '已完成')")
    Map<String, Object> getMemberUsageStatistics(@Param("memberId") Integer memberId);
    
    /**
     * 获取场地使用统计
     */
    @Select("SELECT courtType, COUNT(*) as usageCount, SUM(usedTime) as totalHours " +
            "FROM package_usage_records " +
            "WHERE (status = 'completed' OR status = '已完成') " +
            "GROUP BY courtType " +
            "ORDER BY totalHours DESC")
    List<Map<String, Object>> getCourtUsageStatistics();
    
    /**
     * 获取时间段使用统计
     */
    @Select("SELECT " +
            "HOUR(startTime) as hour, " +
            "COUNT(*) as usageCount, " +
            "SUM(usedTime) as totalHours " +
            "FROM package_usage_records " +
            "WHERE (status = 'completed' OR status = '已完成') " +
            "AND startTime BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY HOUR(startTime) " +
            "ORDER BY hour")
    List<Map<String, Object>> getHourlyUsageStatistics(@Param("startDate") String startDate, 
                                                       @Param("endDate") String endDate);
    
    /**
     * 获取每日使用统计
     */
    @Select("SELECT " +
            "DATE(startTime) as usageDate, " +
            "COUNT(*) as dailyUsageCount, " +
            "SUM(usedTime) as dailyUsedHours, " +
            "COUNT(DISTINCT ppr.memberId) as uniqueMembers " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "WHERE (pur.status = 'completed' OR pur.status = '已完成') " +
            "AND pur.startTime BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE(pur.startTime) " +
            "ORDER BY usageDate DESC")
    List<Map<String, Object>> getDailyUsageStatistics(@Param("startDate") String startDate, 
                                                      @Param("endDate") String endDate);
    
    /**
     * 获取会员最近的使用记录
     */
    @Select("SELECT pur.*, p.name as packageName " +
            "FROM package_usage_records pur " +
            "LEFT JOIN package_purchase_records ppr ON pur.purchaseRecordId = ppr.purchaseRecordId " +
            "LEFT JOIN packages p ON ppr.packageId = p.packageId " +
            "WHERE ppr.memberId = #{memberId} " +
            "ORDER BY pur.createTime DESC " +
            "LIMIT #{limit}")
    List<PackageUsageRecord> getRecentUsageRecordsByMemberId(@Param("memberId") Integer memberId, 
                                                            @Param("limit") Integer limit);
    
    /**
     * 检查是否存在冲突的使用记录
     */
    @Select("SELECT COUNT(*) FROM package_usage_records " +
            "WHERE courtName = #{courtName} " +
            "AND (status IN ('pending', 'using') OR status IN ('待使用', '使用中')) " +
            "AND ((startTime <= #{startTime} AND endTime > #{startTime}) " +
            "OR (startTime < #{endTime} AND endTime >= #{endTime}) " +
            "OR (startTime >= #{startTime} AND endTime <= #{endTime}))")
    int checkTimeConflict(@Param("courtName") String courtName, 
                         @Param("startTime") String startTime, 
                         @Param("endTime") String endTime);
}