package com.example.controller;

import com.example.entity.Court;
import com.example.entity.RestBean;
import com.example.service.CourtService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.util.List;

/**
 * 场地控制器
 */
@RestController
@RequestMapping("/api/courts")
public class CourtController {
    
    @Resource
    private CourtService courtService;
    
    /**
     * 查询所有场地
     */
    @GetMapping
    public RestBean<List<Court>> getAllCourts(@RequestParam(required = false) String courtType) {
        try {
            List<Court> courts;
            if (courtType != null && !courtType.trim().isEmpty()) {
                courts = courtService.getAvailableCourtsByType(courtType);
            } else {
                courts = courtService.getAvailableCourts();
            }
            return RestBean.success(courts);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询场地失败");
        }
    }
    
    /**
     * 根据场地ID查询场地详情
     */
    @GetMapping("/{courtId}")
    public RestBean<Court> getCourtById(@PathVariable Integer courtId) {
        try {
            Court court = courtService.getCourtById(courtId);
            if (court == null) {
                return RestBean.failure(404, "场地不存在");
            }
            return RestBean.success(court);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询场地详情失败");
        }
    }
    
    /**
     * 查询可用场地
     */
    @GetMapping("/available")
    public RestBean<List<Court>> getAvailableCourts(@RequestParam(required = false) String courtType) {
        try {
            List<Court> courts = courtService.getAvailableCourtsByType(courtType);
            return RestBean.success(courts);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询可用场地失败");
        }
    }
    
    /**
     * 获取场地统计信息
     */
    @GetMapping("/statistics")
    public RestBean<Object> getCourtStatistics() {
        try {
            Object statistics = courtService.getCourtStatistics();
            return RestBean.success(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取场地统计信息失败");
        }
    }
    
    // ========== 管理员功能 ==========
    
    /**
     * 创建场地（管理员功能）
     */
    @PostMapping
    public RestBean<String> createCourt(@RequestBody Court court) {
        try {
            if (court.getCourtName() == null || court.getCourtName().trim().isEmpty()) {
                return RestBean.failure(400, "场地名称不能为空");
            }
            if (court.getCourtType() == null || court.getCourtType().trim().isEmpty()) {
                return RestBean.failure(400, "场地类型不能为空");
            }
            
            boolean success = courtService.createCourt(court);
            if (success) {
                return RestBean.success("场地创建成功");
            } else {
                return RestBean.failure(500, "场地创建失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "场地创建失败");
        }
    }
    
    /**
     * 更新场地信息（管理员功能）
     */
    @PutMapping("/{courtId}")
    public RestBean<String> updateCourt(@PathVariable Integer courtId, @RequestBody Court court) {
        try {
            court.setCourtId(courtId);
            boolean success = courtService.updateCourt(court);
            if (success) {
                return RestBean.success("场地更新成功");
            } else {
                return RestBean.failure(500, "场地更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "场地更新失败");
        }
    }
    
    /**
     * 更新场地状态（管理员功能）
     */
    @PutMapping("/{courtId}/status")
    public RestBean<String> updateCourtStatus(@PathVariable Integer courtId, @RequestParam String status) {
        try {
            boolean success = courtService.updateCourtStatus(courtId, status);
            if (success) {
                return RestBean.success("场地状态更新成功");
            } else {
                return RestBean.failure(500, "场地状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "场地状态更新失败");
        }
    }
    
    /**
     * 删除场地（管理员功能）
     */
    @DeleteMapping("/{courtId}")
    public RestBean<String> deleteCourt(@PathVariable Integer courtId) {
        try {
            boolean success = courtService.deleteCourt(courtId);
            if (success) {
                return RestBean.success("场地删除成功");
            } else {
                return RestBean.failure(500, "场地删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "场地删除失败");
        }
    }
    
    /**
     * 管理员查询所有场地（包括停用的）
     */
    @GetMapping("/admin/all")
    public RestBean<List<Court>> getAllCourtsForAdmin() {
        try {
            List<Court> courts = courtService.getAllCourts();
            return RestBean.success(courts);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询场地失败");
        }
    }
    
    /**
     * 获取场地可视化数据（包含当前预约信息）
     */
    @GetMapping("/visualization")
    public RestBean<List<Court>> getCourtsForVisualization() {
        try {
            List<Court> courts = courtService.getCourtsWithCurrentBookings();
            return RestBean.success(courts);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取场地可视化数据失败");
        }
    }
}