package com.example.service;

import com.example.entity.Court;

import java.util.List;

/**
 * 场地服务接口
 */
public interface CourtService {
    
    /**
     * 查询所有场地
     */
    List<Court> getAllCourts();
    
    /**
     * 根据场地类型查询可用场地
     */
    List<Court> getAvailableCourtsByType(String courtType);
    
    /**
     * 根据场地ID查询场地
     */
    Court getCourtById(Integer courtId);
    
    /**
     * 查询所有可用场地
     */
    List<Court> getAvailableCourts();
    
    /**
     * 创建场地（管理员功能）
     */
    boolean createCourt(Court court);
    
    /**
     * 更新场地信息（管理员功能）
     */
    boolean updateCourt(Court court);
    
    /**
     * 更新场地状态（管理员功能）
     */
    boolean updateCourtStatus(Integer courtId, String status);
    
    /**
     * 删除场地（管理员功能）
     */
    boolean deleteCourt(Integer courtId);
    
    /**
     * 获取场地统计信息
     */
    Object getCourtStatistics();
    
    /**
     * 获取带有当前预约信息的场地数据（用于可视化）
     */
    List<Court> getCourtsWithCurrentBookings();
}