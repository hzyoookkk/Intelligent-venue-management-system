package com.example.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 套餐实体类
 */
@Data
public class Package {
    /**
     * 套餐编号（主键）
     */
    private Integer packageId;
    
    /**
     * 套餐名称
     */
    private String name;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 套餐价格
     */
    private BigDecimal price;
    
    /**
     * 包含的场地使用时长（小时）
     */
    private Integer duration;
    
    /**
     * 有效期（天）
     */
    private Integer validityPeriod;
    
    /**
     * 套餐状态（onSale-在售，offSale-下架）
     */
    private String status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 创建者ID（管理员ID）
     */
    private Integer creatorId;
    
    /**
     * 排序顺序
     */
    private Integer sortOrder;
    
    /**
     * 是否支持会员折扣
     */
    private Boolean memberDiscountEnabled;
    
    /**
     * 最低会员等级要求
     */
    private String minMemberLevel;
}