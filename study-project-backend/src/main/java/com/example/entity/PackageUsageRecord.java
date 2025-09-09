package com.example.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 套餐使用记录实体类
 */
@Data
public class PackageUsageRecord {
    /**
     * 使用记录编号（主键）
     */
    private Integer usageRecordId;
    
    /**
     * 购买记录编号（外键）
     */
    private Integer purchaseRecordId;
    
    /**
     * 预约编号（外键，关联预约表）
     */
    private Integer bookingId;
    
    /**
     * 使用时长（小时）
     */
    private Integer usedTime;
    
    /**
     * 使用开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 使用结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 使用场地名称
     */
    private String courtName;
    
    /**
     * 使用场地类型
     */
    private String courtType;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 使用状态（pending-待使用，using-使用中，completed-已完成，cancelled-已取消）
     */
    private String status;
    
    /**
     * 备注
     */
    private String remarks;
    
    // 关联对象
    /**
     * 购买记录信息
     */
    private PackagePurchaseRecord purchaseRecord;
}