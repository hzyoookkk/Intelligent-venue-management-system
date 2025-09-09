package com.example.mapper;

import com.example.entity.Package;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

/**
 * 套餐数据访问层
 */
@Mapper
public interface PackageMapper {
    
    /**
     * 创建套餐
     */
    @Insert("INSERT INTO packages (name, description, price, duration, validityPeriod, status, " +
            "creatorId, sortOrder, memberDiscountEnabled, minMemberLevel) VALUES " +
            "(#{name}, #{description}, #{price}, #{duration}, #{validityPeriod}, #{status}, " +
            "#{creatorId}, #{sortOrder}, #{memberDiscountEnabled}, #{minMemberLevel})")
    @Options(useGeneratedKeys = true, keyProperty = "packageId")
    int createPackage(Package pkg);
    
    /**
     * 根据ID查询套餐
     */
    @Select("SELECT * FROM packages WHERE packageId = #{packageId}")
    Package findPackageById(@Param("packageId") Integer packageId);
    
    /**
     * 查询所有套餐
     */
    @Select("SELECT * FROM packages ORDER BY sortOrder ASC, createTime DESC")
    List<Package> findAllPackages();
    
    /**
     * 查询在售套餐
     */
    @Select("SELECT * FROM packages WHERE status = 'onSale' ORDER BY sortOrder ASC")
    List<Package> findOnSalePackages();
    
    /**
     * 根据会员等级查询可购买套餐
     */
    @Select("SELECT * FROM packages WHERE status = 'onSale' AND " +
            "(minMemberLevel = '普通会员' OR minMemberLevel = #{memberLevel} OR " +
            "#{memberLevel} IN ('银卡会员', '金卡会员', '钻石会员')) " +
            "ORDER BY sortOrder ASC")
    List<Package> findPackagesByMemberLevel(@Param("memberLevel") String memberLevel);
    
    /**
     * 更新套餐信息
     */
    @Update("UPDATE packages SET name = #{name}, description = #{description}, " +
            "price = #{price}, duration = #{duration}, validityPeriod = #{validityPeriod}, " +
            "status = #{status}, sortOrder = #{sortOrder}, memberDiscountEnabled = #{memberDiscountEnabled}, " +
            "minMemberLevel = #{minMemberLevel} WHERE packageId = #{packageId}")
    int updatePackage(Package pkg);
    
    /**
     * 更新套餐状态
     */
    @Update("UPDATE packages SET status = #{status} WHERE packageId = #{packageId}")
    int updatePackageStatus(@Param("packageId") Integer packageId, @Param("status") String status);
    
    /**
     * 删除套餐
     */
    @Delete("DELETE FROM packages WHERE packageId = #{packageId}")
    int deletePackage(@Param("packageId") Integer packageId);
    
    /**
     * 根据名称查询套餐
     */
    @Select("SELECT * FROM packages WHERE name = #{name}")
    Package findPackageByName(@Param("name") String name);
    
    /**
     * 检查套餐名称是否存在
     */
    @Select("SELECT COUNT(*) FROM packages WHERE name = #{name} AND packageId != #{excludeId}")
    int checkPackageNameExists(@Param("name") String name, @Param("excludeId") Integer excludeId);
    
    /**
     * 获取套餐统计信息
     */
    @Select("SELECT * FROM package_statistics ORDER BY totalRevenue DESC")
    List<Map<String, Object>> getPackageStatistics();
    
    /**
     * 根据价格范围查询套餐
     */
    @Select("SELECT * FROM packages WHERE status = 'onSale' AND price BETWEEN #{minPrice} AND #{maxPrice} " +
            "ORDER BY price ASC")
    List<Package> findPackagesByPriceRange(@Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);
    
    /**
     * 获取热门套餐（根据购买量排序）
     */
    @Select("SELECT p.*, COUNT(ppr.purchaseRecordId) as purchaseCount " +
            "FROM packages p " +
            "LEFT JOIN package_purchase_records ppr ON p.packageId = ppr.packageId " +
            "WHERE p.status = 'onSale' " +
            "GROUP BY p.packageId " +
            "ORDER BY purchaseCount DESC, p.sortOrder ASC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getPopularPackages(@Param("limit") Integer limit);
}