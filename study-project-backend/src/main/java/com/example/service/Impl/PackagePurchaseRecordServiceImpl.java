package com.example.service.Impl;

import com.example.entity.Package;
import com.example.entity.PackagePurchaseRecord;
import com.example.entity.Member;
import com.example.mapper.PackagePurchaseRecordMapper;
import com.example.service.PackagePurchaseRecordService;
import com.example.service.PackageService;
import com.example.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 套餐购买记录服务实现类
 */
@Service
public class PackagePurchaseRecordServiceImpl implements PackagePurchaseRecordService {
    
    @Resource
    private PackagePurchaseRecordMapper purchaseRecordMapper;
    
    @Resource
    private PackageService packageService;
    
    @Resource
    private MemberService memberService;
    
    @Override
    @Transactional
    public PackagePurchaseRecord purchasePackage(Integer packageId, Integer memberId, String paymentMethod, String remarks) {
        // 验证购买资格
        Map<String, Object> eligibilityResult = packageService.validatePurchaseEligibility(packageId, memberId);
        if (!(Boolean) eligibilityResult.get("eligible")) {
            throw new IllegalArgumentException((String) eligibilityResult.get("message"));
        }
        
        // 计算价格
        Map<String, Object> priceResult = packageService.calculatePackagePrice(packageId, memberId);
        if (!(Boolean) priceResult.get("success")) {
            throw new IllegalArgumentException((String) priceResult.get("message"));
        }
        
        Package pkg = packageService.getPackageById(packageId);
        Member member = memberService.getMemberById(memberId);
        
        // 创建购买记录
        PackagePurchaseRecord record = new PackagePurchaseRecord();
        record.setPackageId(packageId);
        record.setMemberId(memberId);
        record.setPurchaseTime(LocalDateTime.now());
        
        // 计算到期时间
        LocalDateTime expirationTime = LocalDateTime.now().plusDays(pkg.getValidityPeriod());
        record.setExpirationTime(expirationTime);
        
        record.setUsedDuration(0);
        record.setTotalDuration(pkg.getDuration());
        
        // 设置价格信息
        BigDecimal originalPrice = (BigDecimal) priceResult.get("originalPrice");
        BigDecimal actualPrice = (BigDecimal) priceResult.get("actualPrice");
        BigDecimal discountRate = (BigDecimal) priceResult.get("discountRate");
        
        record.setOriginalPrice(originalPrice);
        record.setActualPrice(actualPrice);
        record.setDiscountRate(discountRate);
        
        record.setStatus("有效");
        record.setPaymentMethod(paymentMethod != null ? paymentMethod : "online");
        record.setOrderNumber(generateOrderNumber());
        record.setRemarks(remarks);
        
        // 保存购买记录
        int result = purchaseRecordMapper.createPurchaseRecord(record);
        if (result <= 0) {
            throw new RuntimeException("创建购买记录失败");
        }
        
        // 增加会员积分（购买金额的1%作为积分）
        int earnedPoints = actualPrice.multiply(BigDecimal.valueOf(0.01)).intValue();
        if (earnedPoints > 0) {
            String pointsDescription = "购买套餐：" + pkg.getName();
            memberService.addMemberPoints(memberId, earnedPoints, pointsDescription, record.getOrderNumber());
        }
        
        return getPurchaseRecordById(record.getPurchaseRecordId());
    }
    
    @Override
    public PackagePurchaseRecord getPurchaseRecordById(Integer purchaseRecordId) {
        if (purchaseRecordId == null || purchaseRecordId <= 0) {
            return null;
        }
        PackagePurchaseRecord record = purchaseRecordMapper.findPurchaseRecordById(purchaseRecordId);
        if (record != null) {
            // 计算剩余时长
            if (record.getTotalDuration() != null && record.getUsedDuration() != null) {
                int remainingDuration = record.getTotalDuration() - record.getUsedDuration();
                record.setRemainingDuration(Math.max(0, remainingDuration));
            } else {
                record.setRemainingDuration(0);
            }
        }
        return record;
    }
    
    @Override
    public List<PackagePurchaseRecord> getPurchaseRecordsByMemberId(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        List<PackagePurchaseRecord> records = purchaseRecordMapper.findPurchaseRecordsByMemberId(memberId);
        return calculateRemainingDuration(records);
    }
    
    @Override
    public List<PackagePurchaseRecord> getActivePurchaseRecordsByMemberId(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        List<PackagePurchaseRecord> records = purchaseRecordMapper.findActivePurchaseRecordsByMemberId(memberId);
        return calculateRemainingDuration(records);
    }
    
    /**
     * 计算剩余时长
     */
    private List<PackagePurchaseRecord> calculateRemainingDuration(List<PackagePurchaseRecord> records) {
        if (records == null || records.isEmpty()) {
            return records;
        }
        
        for (PackagePurchaseRecord record : records) {
            if (record.getTotalDuration() != null && record.getUsedDuration() != null) {
                int remainingDuration = record.getTotalDuration() - record.getUsedDuration();
                record.setRemainingDuration(Math.max(0, remainingDuration));
            } else {
                record.setRemainingDuration(0);
            }
        }
        
        return records;
    }
    
    @Override
    public List<PackagePurchaseRecord> getAllPurchaseRecords() {
        return purchaseRecordMapper.findAllPurchaseRecords();
    }
    
    @Override
    public List<PackagePurchaseRecord> getPurchaseRecordsByPackageId(Integer packageId) {
        if (packageId == null || packageId <= 0) {
            return null;
        }
        return purchaseRecordMapper.findPurchaseRecordsByPackageId(packageId);
    }
    
    @Override
    public boolean updatePurchaseRecordStatus(Integer purchaseRecordId, String status) {
        if (purchaseRecordId == null || status == null) {
            return false;
        }
        
        // 验证状态值（支持中英文状态）
        if (!"active".equals(status) && !"expired".equals(status) && !"used".equals(status) &&
            !"有效".equals(status) && !"已过期".equals(status) && !"已用完".equals(status)) {
            throw new IllegalArgumentException("状态值无效");
        }
        
        return purchaseRecordMapper.updatePurchaseRecordStatus(purchaseRecordId, status) > 0;
    }
    
    @Override
    @Transactional
    public boolean usePackageTime(Integer purchaseRecordId, Integer usedTime) {
        if (purchaseRecordId == null || usedTime == null || usedTime <= 0) {
            return false;
        }
        
        // 验证套餐是否可用
        if (!validatePackageAvailability(purchaseRecordId, usedTime)) {
            return false;
        }
        
        // 更新已使用时长
        int result = purchaseRecordMapper.updateUsedDuration(purchaseRecordId, usedTime);
        if (result <= 0) {
            return false;
        }
        
        // 检查是否用完，如果用完则更新状态
        PackagePurchaseRecord record = getPurchaseRecordById(purchaseRecordId);
        if (record != null && record.getUsedDuration() >= record.getTotalDuration()) {
            updatePurchaseRecordStatus(purchaseRecordId, "已用完");
        }
        
        return true;
    }
    
    @Override
    public PackagePurchaseRecord getPurchaseRecordByOrderNumber(String orderNumber) {
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            return null;
        }
        return purchaseRecordMapper.findPurchaseRecordByOrderNumber(orderNumber);
    }
    
    @Override
    public Map<String, Object> getMemberPackageUsageStats(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return null;
        }
        return purchaseRecordMapper.getMemberPackageUsageStats(memberId);
    }
    
    @Override
    public List<Map<String, Object>> getPackageSalesStatistics(String startDate, String endDate) {
        if (startDate == null || endDate == null) {
            // 默认查询最近30天
            LocalDateTime now = LocalDateTime.now();
            endDate = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            startDate = now.minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return purchaseRecordMapper.getPackageSalesStatistics(startDate, endDate);
    }
    
    @Override
    public Integer getAvailableHoursByMemberId(Integer memberId) {
        if (memberId == null || memberId <= 0) {
            return 0;
        }
        Integer availableHours = purchaseRecordMapper.getAvailableHoursByMemberId(memberId);
        return availableHours != null ? availableHours : 0;
    }
    
    @Override
    public List<PackagePurchaseRecord> getExpiringPackages() {
        return purchaseRecordMapper.getExpiringPackages();
    }
    
    @Override
    public int updateExpiredPackages() {
        return purchaseRecordMapper.updateExpiredPackages();
    }
    
    @Override
    public int updateUsedUpPackages() {
        return purchaseRecordMapper.updateUsedUpPackages();
    }
    
    @Override
    public String generateOrderNumber() {
        // 生成格式：PKG + 年月日时分秒 + 4位随机数
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        Random random = new Random();
        int randomNum = random.nextInt(9000) + 1000; // 生成1000-9999的随机数
        
        return "PKG" + timestamp + randomNum;
    }
    
    @Override
    public boolean validatePackageAvailability(Integer purchaseRecordId, Integer requiredTime) {
        if (purchaseRecordId == null || requiredTime == null || requiredTime <= 0) {
            return false;
        }
        
        PackagePurchaseRecord record = getPurchaseRecordById(purchaseRecordId);
        if (record == null) {
            return false;
        }
        
        // 检查状态
        if (!"active".equals(record.getStatus()) && !"有效".equals(record.getStatus())) {
            return false;
        }
        
        // 检查是否过期
        if (record.getExpirationTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // 检查剩余时长
        int remainingTime = record.getTotalDuration() - record.getUsedDuration();
        if (remainingTime < requiredTime) {
            return false;
        }
        
        return true;
    }
}