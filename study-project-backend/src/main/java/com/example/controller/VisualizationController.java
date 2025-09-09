package com.example.controller;

import com.example.entity.RestBean;
import com.example.entity.Court;
import com.example.entity.Booking;
import com.example.service.BookingService;
import com.example.service.CourtService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 可视化数据控制器
 */
@RestController
@RequestMapping("/api/visualization")
public class VisualizationController {
    
    @Resource
    private BookingService bookingService;
    
    @Resource
    private CourtService courtService;
    
    /**
     * 获取即将开始的预约
     */
    @GetMapping("/bookings/upcoming")
    public RestBean<List<Map<String, Object>>> getUpcomingBookings() {
        try {
            List<Booking> upcomingBookings = bookingService.getUpcomingBookings();
            List<Map<String, Object>> result = new ArrayList<>();
            
            for (Booking booking : upcomingBookings) {
                Map<String, Object> bookingInfo = new HashMap<>();
                bookingInfo.put("bookingId", booking.getBookingId());
                bookingInfo.put("courtName", booking.getCourtName());
                bookingInfo.put("memberName", booking.getMemberUsername());
                bookingInfo.put("startTime", booking.getStartTime().toString());
                bookingInfo.put("endTime", booking.getEndTime().toString());
                result.add(bookingInfo);
            }
            
            return RestBean.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取即将开始的预约失败");
        }
    }
    
    /**
     * 获取今日统计数据
     */
    @GetMapping("/statistics/today")
    public RestBean<Map<String, Object>> getTodayStatistics() {
        try {
            Object statsObj = bookingService.getTodayStatistics();
            Map<String, Object> stats = (Map<String, Object>) statsObj;
            
            return RestBean.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取今日统计数据失败");
        }
    }
    
    /**
     * 获取场地使用统计
     */
    @GetMapping("/statistics/courts/usage")
    public RestBean<Map<String, Object>> getCourtUsageStatistics(
            @RequestParam(required = false) Integer courtId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "day") String interval) {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 模拟数据
            List<Map<String, Object>> usageData = new ArrayList<>();
            
            Map<String, Object> usage1 = new HashMap<>();
            usage1.put("courtName", "羽毛球场A1");
            usage1.put("totalHours", 8.5);
            usage1.put("bookingCount", 5);
            usage1.put("revenue", 680);
            usage1.put("occupancyRate", 85.0);
            usageData.add(usage1);
            
            Map<String, Object> usage2 = new HashMap<>();
            usage2.put("courtName", "篮球场B1");
            usage2.put("totalHours", 6.0);
            usage2.put("bookingCount", 3);
            usage2.put("revenue", 540);
            usage2.put("occupancyRate", 60.0);
            usageData.add(usage2);
            
            stats.put("usageData", usageData);
            stats.put("totalRevenue", 1220);
            stats.put("averageOccupancyRate", 72.5);
            
            return RestBean.success(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取场地使用统计失败");
        }
    }
    
    /**
     * 获取实时场地状态
     */
    @GetMapping("/courts/realtime-status")
    public RestBean<Map<String, Object>> getRealtimeCourtStatus() {
        try {
            Map<String, Object> status = new HashMap<>();
            
            // 获取真实场地数据
            List<Court> allCourts = courtService.getAllCourts();
            Map<String, Integer> statusCounts = new HashMap<>();
            statusCounts.put("available", 0);
            statusCounts.put("occupied", 0);
            statusCounts.put("maintenance", 0);
            statusCounts.put("disabled", 0);
            
            LocalDateTime now = LocalDateTime.now();
            
            for (Court court : allCourts) {
                String realStatus = determineCourtRealTimeStatus(court, now);
                statusCounts.put(realStatus, statusCounts.get(realStatus) + 1);
            }
            
            int totalCourts = allCourts.size();
            int occupiedCourts = statusCounts.get("occupied");
            double occupancyRate = totalCourts > 0 ? (double) occupiedCourts / totalCourts * 100 : 0;
            
            status.put("statusCounts", statusCounts);
            status.put("totalCourts", totalCourts);
            status.put("occupancyRate", Math.round(occupancyRate * 10.0) / 10.0);
            status.put("lastUpdate", now.toString());
            
            return RestBean.success(status);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取实时场地状态失败");
        }
    }

    /**
     * 获取场地可视化数据
     */
    @GetMapping("/courts/visualization")
    public RestBean<List<Map<String, Object>>> getCourtsForVisualization() {
        try {
            List<Map<String, Object>> courts = new ArrayList<>();
            
            // 获取真实场地数据
            List<Court> allCourts = courtService.getAllCourts();
            LocalDateTime now = LocalDateTime.now();
            
            for (Court court : allCourts) {
                Map<String, Object> courtData = new HashMap<>();
                courtData.put("courtId", court.getCourtId());
                courtData.put("courtName", court.getCourtName());
                courtData.put("courtType", court.getCourtType());
                
                // 确定场地实时状态
                String realStatus = determineCourtRealTimeStatus(court, now);
                courtData.put("status", realStatus);
                
                // 添加位置信息（如果没有则生成默认值）
                courtData.put("location", "区域" + ((court.getCourtId() - 1) / 4 + 1));
                courtData.put("capacity", court.getCapacity() != null ? court.getCapacity() : 4);
                courtData.put("hourlyRate", court.getHourlyRate());
                courtData.put("facilities", court.getFacilities());
                
                // 如果场地正在使用中，获取当前预约信息
                if ("occupied".equals(realStatus)) {
                    Map<String, Object> currentBooking = getCurrentBookingInfo(court.getCourtId(), now);
                    if (currentBooking != null) {
                        courtData.put("currentBooking", currentBooking);
                    }
                }
                
                courts.add(courtData);
            }
            
            return RestBean.success(courts);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取场地可视化数据失败");
        }
    }
    
    /**
     * 确定场地实时状态
     */
    private String determineCourtRealTimeStatus(Court court, LocalDateTime now) {
        // 首先检查场地基础状态
        if ("underMaintenance".equals(court.getStatus())) {
            return "maintenance";
        }
        if ("disabled".equals(court.getStatus())) {
            return "disabled";
        }
        
        // 检查当前是否有进行中的预约
        try {
            List<Booking> courtBookings = bookingService.getBookingsByCourtId(court.getCourtId());
            for (Booking booking : courtBookings) {
                if (("upcoming".equals(booking.getStatus()) || "ongoing".equals(booking.getStatus()) || "已确认".equals(booking.getStatus())) 
                    && booking.getStartTime() != null && booking.getEndTime() != null) {
                    
                    // 检查当前时间是否在预约时间范围内
                    if (!now.isBefore(booking.getStartTime()) && now.isBefore(booking.getEndTime())) {
                        return "occupied"; // 使用中
                    }
                    
                    // 检查是否有即将开始的预约（30分钟内）
                    if (now.isBefore(booking.getStartTime()) && 
                        Duration.between(now, booking.getStartTime()).toMinutes() <= 30) {
                        return "booked"; // 已预约
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return "available"; // 可用
    }
    
    /**
     * 获取当前预约信息
     */
    private Map<String, Object> getCurrentBookingInfo(Integer courtId, LocalDateTime now) {
        try {
            List<Booking> courtBookings = bookingService.getBookingsByCourtId(courtId);
            for (Booking booking : courtBookings) {
                if (("upcoming".equals(booking.getStatus()) || "ongoing".equals(booking.getStatus()) || "已确认".equals(booking.getStatus())) 
                    && booking.getStartTime() != null && booking.getEndTime() != null
                    && !now.isBefore(booking.getStartTime()) && now.isBefore(booking.getEndTime())) {
                    
                    Map<String, Object> bookingInfo = new HashMap<>();
                    bookingInfo.put("bookingId", booking.getBookingId());
                    bookingInfo.put("memberUsername", booking.getMemberUsername());
                    bookingInfo.put("startTime", booking.getStartTime().toString());
                    bookingInfo.put("endTime", booking.getEndTime().toString());
                    bookingInfo.put("estimatedPeople", booking.getEstimatedPeople());
                    return bookingInfo;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}