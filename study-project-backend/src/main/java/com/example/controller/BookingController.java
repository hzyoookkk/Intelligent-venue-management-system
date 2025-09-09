package com.example.controller;

import com.example.entity.Booking;
import com.example.entity.RestBean;
import com.example.service.BookingService;
import com.example.service.PackageUsageRecordService;
import com.example.service.PackagePurchaseRecordService;
import com.example.service.CourtService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约控制器
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    
    @Resource
    private BookingService bookingService;
    
    @Resource
    private PackageUsageRecordService packageUsageRecordService;
    
    @Resource
    private PackagePurchaseRecordService packagePurchaseRecordService;
    
    @Resource
    private CourtService courtService;
    
    /**
     * 创建预约
     */
    @PostMapping
    public RestBean<String> createBooking(@RequestBody Map<String, Object> requestData) {
        try {
            // 从请求数据中提取预约信息
            Booking booking = new Booking();
            booking.setCourtId((Integer) requestData.get("courtId"));
            booking.setMemberId((Integer) requestData.get("memberId"));
            // 使用自定义格式解析日期时间
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            booking.setStartTime(java.time.LocalDateTime.parse((String) requestData.get("startTime"), formatter));
            booking.setEndTime(java.time.LocalDateTime.parse((String) requestData.get("endTime"), formatter));
            booking.setEstimatedPeople((Integer) requestData.get("estimatedPeople"));
            booking.setRemarks((String) requestData.get("remarks"));
            
            // 预约时长计算已移除，因为数据库表结构中没有 durationHours 字段
            
            // 获取套餐和折扣信息
            Integer packageId = (Integer) requestData.get("packageId");
            // 安全地转换数字类型
            Double finalAmount = null;
            if (requestData.get("finalAmount") != null) {
                Object finalAmountObj = requestData.get("finalAmount");
                if (finalAmountObj instanceof Number) {
                    finalAmount = ((Number) finalAmountObj).doubleValue();
                }
            }
            Double memberDiscount = null;
            if (requestData.get("memberDiscount") != null) {
                Object memberDiscountObj = requestData.get("memberDiscount");
                if (memberDiscountObj instanceof Number) {
                    memberDiscount = ((Number) memberDiscountObj).doubleValue();
                }
            }
            Double packageDeduction = null;
            if (requestData.get("packageDeduction") != null) {
                Object packageDeductionObj = requestData.get("packageDeduction");
                if (packageDeductionObj instanceof Number) {
                    packageDeduction = ((Number) packageDeductionObj).doubleValue();
                }
            }
            
            // 参数验证
            if (booking.getCourtId() == null) {
                return RestBean.failure(400, "场地编号不能为空");
            }
            if (booking.getMemberId() == null) {
                return RestBean.failure(400, "会员编号不能为空");
            }
            if (booking.getStartTime() == null) {
                return RestBean.failure(400, "预约开始时间不能为空");
            }
            if (booking.getEndTime() == null) {
                return RestBean.failure(400, "预约结束时间不能为空");
            }
            
            // 验证预约时间
            if (!bookingService.validateBookingTime(booking.getStartTime(), booking.getEndTime())) {
                return RestBean.failure(400, "预约时间无效");
            }
            
            // 检查时间冲突
            if (bookingService.checkTimeConflict(booking.getCourtId(), booking.getStartTime(), booking.getEndTime())) {
                return RestBean.failure(409, "该时间段已被预约");
            }
            
            // 设置最终金额
            if (finalAmount != null) {
                booking.setTotalAmount(BigDecimal.valueOf(finalAmount));
            }
            
            // 创建预约
            boolean success = bookingService.createBooking(booking);
            if (success) {
                // 添加详细的参数日志
            System.out.println("预约请求参数 - packageId: " + packageId + ", packageDeduction: " + packageDeduction);
            System.out.println("packageId是否为null: " + (packageId == null));
            System.out.println("packageDeduction是否为null: " + (packageDeduction == null));
            if (packageDeduction != null) {
                System.out.println("packageDeduction值: " + packageDeduction + ", 是否大于0: " + (packageDeduction > 0));
            }
            
            // 如果使用了套餐，需要记录套餐使用情况
            if (packageId != null && packageDeduction != null && packageDeduction > 0) {
                try {
                    System.out.println("开始创建套餐使用记录 - packageId: " + packageId + ", packageDeduction: " + packageDeduction);
                        
                        // 计算使用的小时数
                        long hours = java.time.Duration.between(booking.getStartTime(), booking.getEndTime()).toHours();
                        System.out.println("计算使用小时数: " + hours);
                        
                        // 根据packageId和memberId找到对应的purchaseRecordId
                        List<com.example.entity.PackagePurchaseRecord> activeRecords = 
                            packagePurchaseRecordService.getActivePurchaseRecordsByMemberId(booking.getMemberId());
                        System.out.println("找到活跃套餐记录数量: " + (activeRecords != null ? activeRecords.size() : 0));
                        
                        com.example.entity.PackagePurchaseRecord targetRecord = null;
                        for (com.example.entity.PackagePurchaseRecord record : activeRecords) {
                            System.out.println("检查套餐记录 - packageId: " + record.getPackageId() + ", usedDuration: " + record.getUsedDuration() + ", totalDuration: " + record.getTotalDuration());
                            if (record.getPackageId().equals(packageId) && 
                                record.getUsedDuration() < record.getTotalDuration()) {
                                targetRecord = record;
                                System.out.println("找到目标套餐记录 - purchaseRecordId: " + record.getPurchaseRecordId());
                                break;
                            }
                        }
                        
                        if (targetRecord != null) {
                            // 更新套餐使用记录
                            System.out.println("更新套餐使用时长...");
                            packagePurchaseRecordService.usePackageTime(targetRecord.getPurchaseRecordId(), (int) hours);
                            
                            // 创建套餐使用记录
                             com.example.entity.Court court = courtService.getCourtById(booking.getCourtId());
                             String courtName = court != null ? court.getCourtName() : "未知场地";
                             String courtType = court != null ? court.getCourtType() : "未知类型";
                            System.out.println("场地信息 - courtName: " + courtName + ", courtType: " + courtType);
                            
                            String startTimeStr = booking.getStartTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            String endTimeStr = booking.getEndTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                            System.out.println("时间信息 - startTime: " + startTimeStr + ", endTime: " + endTimeStr);
                            
                            System.out.println("调用套餐使用记录服务...");
                            packageUsageRecordService.usePackageForBooking(
                                targetRecord.getPurchaseRecordId(),
                                booking.getBookingId(),
                                (int) hours,
                                startTimeStr,
                                endTimeStr,
                                courtName,
                                courtType,
                                booking.getRemarks()
                            );
                            System.out.println("套餐使用记录创建成功");
                        } else {
                            System.err.println("未找到可用的套餐购买记录 - packageId: " + packageId + ", memberId: " + booking.getMemberId());
                        }
                    } catch (Exception e) {
                        System.err.println("套餐使用记录创建失败: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
                
                return RestBean.success("预约创建成功");
            } else {
                return RestBean.failure(500, "预约创建失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "预约创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据预约ID查询预约详情
     */
    @GetMapping("/{bookingId}")
    public RestBean<Booking> getBookingById(@PathVariable Integer bookingId) {
        try {
            Booking booking = bookingService.getBookingById(bookingId);
            if (booking == null) {
                return RestBean.failure(404, "预约不存在");
            }
            return RestBean.success(booking);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询预约详情失败");
        }
    }
    
    /**
     * 查看预约记录（用户）
     */
    @GetMapping("/user/{memberId}")
    public RestBean<Map<String, Object>> getBookingsByMemberId(@PathVariable Integer memberId, 
                                                              @RequestParam(required = false) String status,
                                                              @RequestParam(required = false) String paymentStatus,
                                                              @RequestParam(required = false) String startDate,
                                                              @RequestParam(required = false) String endDate,
                                                              @RequestParam(defaultValue = "1") Integer page,
                                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 获取分页数据
            List<Booking> bookings = bookingService.getBookingsByMemberIdWithFilters(memberId, status, paymentStatus, startDate, endDate, page, pageSize);
            
            // 获取总数
            int total = bookingService.countBookingsByMemberIdWithFilters(memberId, status, paymentStatus, startDate, endDate);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("bookings", bookings);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
            
            return RestBean.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询预约记录失败");
        }
    }
    
    /**
     * 根据场地ID查询预约记录
     */
    @GetMapping("/court/{courtId}")
    public RestBean<List<Booking>> getBookingsByCourtId(@PathVariable Integer courtId) {
        try {
            List<Booking> bookings = bookingService.getBookingsByCourtId(courtId);
            return RestBean.success(bookings);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询场地预约记录失败");
        }
    }
    
    /**
     * 根据日期查询预约记录
     */
    @GetMapping("/date/{date}")
    public RestBean<List<Booking>> getBookingsByDate(@PathVariable String date) {
        try {
            List<Booking> bookings = bookingService.getBookingsByDate(date);
            return RestBean.success(bookings);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询日期预约记录失败");
        }
    }
    
    /**
     * 取消预约
     */
    @DeleteMapping("/{bookingId}")
    public RestBean<String> cancelBooking(@PathVariable Integer bookingId, 
                                         @RequestParam(required = false) String cancelReason) {
        try {
            boolean success = bookingService.cancelBooking(bookingId, cancelReason);
            if (success) {
                return RestBean.success("预约取消成功");
            } else {
                return RestBean.failure(500, "预约取消失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "预约取消失败");
        }
    }
    
    /**
     * 更新预约信息
     */
    @PutMapping("/{bookingId}")
    public RestBean<String> updateBooking(@PathVariable Integer bookingId, @RequestBody Booking booking) {
        try {
            booking.setBookingId(bookingId);
            
            // 验证预约时间
            if (!bookingService.validateBookingTime(booking.getStartTime(), booking.getEndTime())) {
                return RestBean.failure(400, "预约时间无效");
            }
            
            boolean success = bookingService.updateBooking(booking);
            if (success) {
                return RestBean.success("预约更新成功");
            } else {
                return RestBean.failure(500, "预约更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "预约更新失败");
        }
    }
    
    /**
     * 更新预约状态
     */
    @PutMapping("/{bookingId}/status")
    public RestBean<String> updateBookingStatus(@PathVariable Integer bookingId, @RequestParam String status) {
        try {
            boolean success = bookingService.updateBookingStatus(bookingId, status);
            if (success) {
                return RestBean.success("预约状态更新成功");
            } else {
                return RestBean.failure(500, "预约状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "预约状态更新失败");
        }
    }
    
    /**
     * 更新支付状态
     */
    @PutMapping("/{bookingId}/payment")
    public RestBean<String> updatePaymentStatus(@PathVariable Integer bookingId, @RequestParam String paymentStatus) {
        try {
            boolean success = bookingService.updatePaymentStatus(bookingId, paymentStatus);
            if (success) {
                return RestBean.success("支付状态更新成功");
            } else {
                return RestBean.failure(500, "支付状态更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "支付状态更新失败");
        }
    }
    
    /**
     * 获取预约统计信息
     */
    @GetMapping("/statistics")
    public RestBean<Object> getBookingStatistics() {
        try {
            Object statistics = bookingService.getBookingStatistics();
            return RestBean.success(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取预约统计信息失败");
        }
    }
    
    /**
     * 获取会员预约统计信息
     */
    @GetMapping("/statistics/member/{memberId}")
    public RestBean<Object> getMemberBookingStatistics(@PathVariable Integer memberId) {
        try {
            Object statistics = bookingService.getMemberBookingStatistics(memberId);
            return RestBean.success(statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "获取会员预约统计信息失败");
        }
    }
    
    /**
     * 调试接口：检查数据库中的预约记录
     */
    @GetMapping("/debug/check")
    public RestBean<Object> debugCheckBookings() {
        try {
            List<Booking> allBookings = bookingService.getAllBookings();
            Map<String, Object> debugInfo = new HashMap<>();
            debugInfo.put("totalBookings", allBookings.size());
            debugInfo.put("bookings", allBookings);
            
            // 检查最近的预约记录
            if (!allBookings.isEmpty()) {
                debugInfo.put("latestBooking", allBookings.get(allBookings.size() - 1));
            }
            
            return RestBean.success(debugInfo);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "调试检查失败: " + e.getMessage());
        }
    }
    
    // ========== 管理员功能 ==========
    
    /**
     * 查询所有预约记录（管理员功能）
     */
    @GetMapping("/admin/all")
    public RestBean<List<Booking>> getAllBookings() {
        try {
            List<Booking> bookings = bookingService.getAllBookings();
            return RestBean.success(bookings);
        } catch (Exception e) {
            e.printStackTrace();
            return RestBean.failure(500, "查询所有预约记录失败");
        }
    }
}