package com.example.service.Impl;

import com.example.entity.Package;
import com.example.entity.Member;
import com.example.entity.MemberLevel;
import com.example.mapper.PackageMapper;
import com.example.service.PackageService;
import com.example.service.MemberService;
import com.example.service.MemberLevelService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 套餐服务实现类
 */
@Service
public class PackageServiceImpl implements PackageService {
    
    @Resource
    private PackageMapper packageMapper;
    
    @Resource
    private MemberService memberService;
    
    @Resource
    private MemberLevelService memberLevelService;
    
    @Override
    @Transactional
    public Package createPackage(Package pkg) {
        if (pkg == null) {
            throw new IllegalArgumentException("套餐信息不能为空");
        }
        
        // 验证必填字段
        validatePackageInfo(pkg);
        
        // 检查套餐名称是否已存在
        if (checkPackageNameExists(pkg.getName(), null)) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        // 设置默认值
        if (pkg.getStatus() == null) {
            pkg.setStatus("onSale");
        }
        if (pkg.getSortOrder() == null) {
            pkg.setSortOrder(0);
        }
        if (pkg.getMemberDiscountEnabled() == null) {
            pkg.setMemberDiscountEnabled(true);
        }
        if (pkg.getMinMemberLevel() == null) {
            pkg.setMinMemberLevel("普通会员");
        }
        
        pkg.setCreateTime(LocalDateTime.now());
        pkg.setUpdateTime(LocalDateTime.now());
        
        int result = packageMapper.createPackage(pkg);
        if (result > 0) {
            return pkg;
        } else {
            throw new RuntimeException("创建套餐失败");
        }
    }
    
    @Override
    public Package getPackageById(Integer packageId) {
        if (packageId == null || packageId <= 0) {
            return null;
        }
        return packageMapper.findPackageById(packageId);
    }
    
    @Override
    public List<Package> getAllPackages() {
        return packageMapper.findAllPackages();
    }
    
    @Override
    public List<Package> getOnSalePackages() {
        return packageMapper.findOnSalePackages();
    }
    
    @Override
    public List<Package> getPackagesByMemberLevel(String memberLevel) {
        if (memberLevel == null || memberLevel.trim().isEmpty()) {
            return getOnSalePackages();
        }
        return packageMapper.findPackagesByMemberLevel(memberLevel);
    }
    
    @Override
    @Transactional
    public Package updatePackage(Package pkg) {
        if (pkg == null || pkg.getPackageId() == null) {
            throw new IllegalArgumentException("套餐信息不能为空");
        }
        
        // 验证套餐是否存在
        Package existing = packageMapper.findPackageById(pkg.getPackageId());
        if (existing == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        // 验证必填字段
        validatePackageInfo(pkg);
        
        // 检查套餐名称是否已存在（排除当前套餐）
        if (checkPackageNameExists(pkg.getName(), pkg.getPackageId())) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        pkg.setUpdateTime(LocalDateTime.now());
        
        int result = packageMapper.updatePackage(pkg);
        if (result > 0) {
            return packageMapper.findPackageById(pkg.getPackageId());
        } else {
            throw new RuntimeException("更新套餐失败");
        }
    }
    
    @Override
    public boolean updatePackageStatus(Integer packageId, String status) {
        if (packageId == null || status == null) {
            return false;
        }
        
        // 验证状态值
        if (!"onSale".equals(status) && !"offSale".equals(status)) {
            throw new IllegalArgumentException("状态值无效");
        }
        
        return packageMapper.updatePackageStatus(packageId, status) > 0;
    }
    
    @Override
    public boolean deletePackage(Integer packageId) {
        if (packageId == null || packageId <= 0) {
            return false;
        }
        
        // 验证套餐是否存在
        Package existing = packageMapper.findPackageById(packageId);
        if (existing == null) {
            return false;
        }
        
        return packageMapper.deletePackage(packageId) > 0;
    }
    
    @Override
    public boolean checkPackageNameExists(String name, Integer excludeId) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        int excludeIdValue = excludeId != null ? excludeId : 0;
        return packageMapper.checkPackageNameExists(name, excludeIdValue) > 0;
    }
    
    @Override
    public List<Map<String, Object>> getPackageStatistics() {
        return packageMapper.getPackageStatistics();
    }
    
    @Override
    public List<Package> getPackagesByPriceRange(Double minPrice, Double maxPrice) {
        if (minPrice == null) minPrice = 0.0;
        if (maxPrice == null) maxPrice = Double.MAX_VALUE;
        
        if (minPrice > maxPrice) {
            throw new IllegalArgumentException("最低价格不能大于最高价格");
        }
        
        return packageMapper.findPackagesByPriceRange(minPrice, maxPrice);
    }
    
    @Override
    public List<Map<String, Object>> getPopularPackages(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return packageMapper.getPopularPackages(limit);
    }
    
    @Override
    public Map<String, Object> calculatePackagePrice(Integer packageId, Integer memberId) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取套餐信息
        Package pkg = packageMapper.findPackageById(packageId);
        if (pkg == null) {
            result.put("success", false);
            result.put("message", "套餐不存在");
            return result;
        }
        
        // 获取会员信息
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            result.put("success", false);
            result.put("message", "会员不存在");
            return result;
        }
        
        BigDecimal originalPrice = pkg.getPrice();
        BigDecimal actualPrice = originalPrice;
        BigDecimal discountRate = BigDecimal.ONE;
        String discountInfo = "无折扣";
        
        // 检查是否支持会员折扣
        if (pkg.getMemberDiscountEnabled() != null && pkg.getMemberDiscountEnabled()) {
            // 获取会员等级信息
            MemberLevel memberLevel = memberLevelService.getMemberLevelByName(member.getLevel());
            if (memberLevel != null && memberLevel.getDiscountRate() != null && memberLevel.getDiscountRate() > 0) {
                // 计算折扣
                double levelDiscountRate = 1.0 - memberLevel.getDiscountRate();
                discountRate = BigDecimal.valueOf(levelDiscountRate);
                actualPrice = originalPrice.multiply(discountRate).setScale(2, RoundingMode.HALF_UP);
                
                double discountPercent = memberLevel.getDiscountRate() * 100;
                discountInfo = String.format("%s享受%.1f%%折扣", member.getLevel(), (100 - discountPercent));
            }
        }
        
        result.put("success", true);
        result.put("packageId", packageId);
        result.put("packageName", pkg.getName());
        result.put("originalPrice", originalPrice);
        result.put("actualPrice", actualPrice);
        result.put("discountRate", discountRate);
        result.put("discountInfo", discountInfo);
        result.put("memberLevel", member.getLevel());
        result.put("savedAmount", originalPrice.subtract(actualPrice));
        
        return result;
    }
    
    @Override
    public Map<String, Object> validatePurchaseEligibility(Integer packageId, Integer memberId) {
        Map<String, Object> result = new HashMap<>();
        
        // 获取套餐信息
        Package pkg = packageMapper.findPackageById(packageId);
        if (pkg == null) {
            result.put("eligible", false);
            result.put("message", "套餐不存在");
            return result;
        }
        
        // 检查套餐状态
        if (!"onSale".equals(pkg.getStatus())) {
            result.put("eligible", false);
            result.put("message", "套餐已下架");
            return result;
        }
        
        // 获取会员信息
        Member member = memberService.getMemberById(memberId);
        if (member == null) {
            result.put("eligible", false);
            result.put("message", "会员不存在");
            return result;
        }
        
        // 检查会员等级要求
        if (pkg.getMinMemberLevel() != null && !pkg.getMinMemberLevel().equals("普通会员")) {
            if (!checkMemberLevelEligibility(member.getLevel(), pkg.getMinMemberLevel())) {
                result.put("eligible", false);
                result.put("message", "您的会员等级不足，需要" + pkg.getMinMemberLevel() + "及以上等级");
                return result;
            }
        }
        
        result.put("eligible", true);
        result.put("message", "可以购买");
        result.put("packageInfo", pkg);
        result.put("memberInfo", member);
        
        return result;
    }
    
    /**
     * 验证套餐信息
     */
    private void validatePackageInfo(Package pkg) {
        if (pkg.getName() == null || pkg.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("套餐名称不能为空");
        }
        
        if (pkg.getPrice() == null || pkg.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("套餐价格必须大于0");
        }
        
        if (pkg.getDuration() == null || pkg.getDuration() <= 0) {
            throw new IllegalArgumentException("套餐时长必须大于0");
        }
        
        if (pkg.getValidityPeriod() == null || pkg.getValidityPeriod() <= 0) {
            throw new IllegalArgumentException("有效期必须大于0");
        }
    }
    
    /**
     * 检查会员等级是否满足要求
     */
    private boolean checkMemberLevelEligibility(String memberLevel, String requiredLevel) {
        // 定义等级优先级
        Map<String, Integer> levelPriority = new HashMap<>();
        levelPriority.put("普通会员", 1);
        levelPriority.put("银卡会员", 2);
        levelPriority.put("金卡会员", 3);
        levelPriority.put("钻石会员", 4);
        
        Integer memberPriority = levelPriority.get(memberLevel);
        Integer requiredPriority = levelPriority.get(requiredLevel);
        
        if (memberPriority == null || requiredPriority == null) {
            return false;
        }
        
        return memberPriority >= requiredPriority;
    }
}