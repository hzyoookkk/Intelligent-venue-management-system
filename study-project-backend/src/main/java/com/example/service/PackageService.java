package com.example.service;

import com.example.entity.Package;
import java.util.List;
import java.util.Map;

/**
 * 套餐服务接口
 */
public interface PackageService {
    
    /**
     * 创建套餐
     */
    Package createPackage(Package pkg);
    
    /**
     * 根据ID获取套餐
     */
    Package getPackageById(Integer packageId);
    
    /**
     * 获取所有套餐
     */
    List<Package> getAllPackages();
    
    /**
     * 获取在售套餐
     */
    List<Package> getOnSalePackages();
    
    /**
     * 根据会员等级获取可购买套餐
     */
    List<Package> getPackagesByMemberLevel(String memberLevel);
    
    /**
     * 更新套餐
     */
    Package updatePackage(Package pkg);
    
    /**
     * 更新套餐状态
     */
    boolean updatePackageStatus(Integer packageId, String status);
    
    /**
     * 删除套餐
     */
    boolean deletePackage(Integer packageId);
    
    /**
     * 检查套餐名称是否存在
     */
    boolean checkPackageNameExists(String name, Integer excludeId);
    
    /**
     * 获取套餐统计信息
     */
    List<Map<String, Object>> getPackageStatistics();
    
    /**
     * 根据价格范围查询套餐
     */
    List<Package> getPackagesByPriceRange(Double minPrice, Double maxPrice);
    
    /**
     * 获取热门套餐
     */
    List<Map<String, Object>> getPopularPackages(Integer limit);
    
    /**
     * 计算套餐实际价格（考虑会员折扣）
     */
    Map<String, Object> calculatePackagePrice(Integer packageId, Integer memberId);
    
    /**
     * 验证套餐购买资格
     */
    Map<String, Object> validatePurchaseEligibility(Integer packageId, Integer memberId);
}