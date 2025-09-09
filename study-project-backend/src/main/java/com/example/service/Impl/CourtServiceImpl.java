package com.example.service.Impl;

import com.example.entity.Court;
import com.example.mapper.CourtMapper;
import com.example.service.CourtService;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场地服务实现类
 */
@Service
public class CourtServiceImpl implements CourtService {
    
    @Resource
    private CourtMapper courtMapper;
    
    @Override
    public List<Court> getAllCourts() {
        return courtMapper.findAllCourts();
    }
    
    @Override
    public List<Court> getAvailableCourtsByType(String courtType) {
        if (courtType == null || courtType.trim().isEmpty()) {
            return courtMapper.findAvailableCourts();
        }
        return courtMapper.findCourtsByType(courtType);
    }
    
    @Override
    public Court getCourtById(Integer courtId) {
        if (courtId == null) {
            return null;
        }
        return courtMapper.findCourtById(courtId);
    }
    
    @Override
    public List<Court> getAvailableCourts() {
        return courtMapper.findAvailableCourts();
    }
    
    @Override
    public boolean createCourt(Court court) {
        if (court == null || court.getCourtName() == null || court.getCourtType() == null) {
            return false;
        }
        
        // 设置默认值
        if (court.getStatus() == null) {
            court.setStatus("available");
        }
        if (court.getCapacity() == null) {
            court.setCapacity(0);
        }
        
        try {
            return courtMapper.insertCourt(court) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateCourt(Court court) {
        if (court == null || court.getCourtId() == null) {
            return false;
        }
        
        try {
            return courtMapper.updateCourt(court) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateCourtStatus(Integer courtId, String status) {
        if (courtId == null || status == null) {
            return false;
        }
        
        // 验证状态值
        if (!"available".equals(status) && !"underMaintenance".equals(status) && !"disabled".equals(status)) {
            return false;
        }
        
        try {
            return courtMapper.updateCourtStatus(courtId, status) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deleteCourt(Integer courtId) {
        if (courtId == null) {
            return false;
        }
        
        try {
            return courtMapper.deleteCourt(courtId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public Object getCourtStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 总场地数
            statistics.put("totalCourts", courtMapper.countCourts());
            
            // 可用场地数
            statistics.put("availableCourts", courtMapper.countCourtsByStatus("available"));
            
            // 维护中场地数
            statistics.put("maintenanceCourts", courtMapper.countCourtsByStatus("underMaintenance"));
            
            // 禁用场地数
            statistics.put("disabledCourts", courtMapper.countCourtsByStatus("disabled"));
            
            // 各类型场地数量
            Map<String, Integer> courtTypeCount = new HashMap<>();
            courtTypeCount.put("badminton", courtMapper.countCourtsByType("badminton"));
            courtTypeCount.put("basketball", courtMapper.countCourtsByType("basketball"));
            courtTypeCount.put("tennis", courtMapper.countCourtsByType("tennis"));
            courtTypeCount.put("pingpong", courtMapper.countCourtsByType("pingpong"));
            statistics.put("courtTypeCount", courtTypeCount);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return statistics;
    }
    
    @Override
    public List<Court> getCourtsWithCurrentBookings() {
        try {
            // 获取所有场地
            List<Court> courts = courtMapper.findAllCourts();
            
            // 为每个场地添加当前预约信息（这里使用模拟数据）
            // 实际实现中应该查询预约表获取当前时间段的预约信息
            for (Court court : courts) {
                // 模拟当前预约信息
                if (court.getCourtId() % 3 == 0) {
                    // 模拟部分场地有当前预约
                    Map<String, Object> currentBooking = new HashMap<>();
                    currentBooking.put("userName", "用户" + (court.getCourtId() % 5 + 1));
                    currentBooking.put("startTime", "14:00");
                    currentBooking.put("endTime", "16:00");
                    // 注意：这里需要在Court实体类中添加currentBooking字段
                    // court.setCurrentBooking(currentBooking);
                }
            }
            
            return courts;
        } catch (Exception e) {
            e.printStackTrace();
            return getAllCourts(); // 出错时返回基本场地信息
        }
    }
}