package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场地实体类
 */
@Data
public class Court {
    /**
     * 场地编号
     */
    private Integer courtId;
    
    /**
     * 场地名称
     */
    private String courtName;
    
    /**
     * 场地类型（如badminton、basketball、tennis等）
     */
    private String courtType;
    
    /**
     * 场地状态（available-可用、underMaintenance-维护中、disabled-禁用）
     */
    private String status;
    
    /**
     * 场地描述
     */
    private String description;
    
    /**
     * 每小时费用
     */
    private BigDecimal hourlyRate;
    
    /**
     * 场地容量（最大人数）
     */
    private Integer capacity;
    
    /**
     * 场地设施描述
     */
    private String facilities;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}