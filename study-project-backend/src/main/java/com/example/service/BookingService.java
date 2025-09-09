package com.example.service;

import com.example.entity.Booking;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约服务接口
 */
public interface BookingService {
    
    /**
     * 创建预约
     */
    boolean createBooking(Booking booking);
    
    /**
     * 根据预约ID查询预约
     */
    Booking getBookingById(Integer bookingId);
    
    /**
     * 根据会员ID查询预约记录
     */
    List<Booking> getBookingsByMemberId(Integer memberId);
    
    /**
     * 根据会员ID和状态查询预约记录
     */
    List<Booking> getBookingsByMemberIdAndStatus(Integer memberId, String status);
    
    /**
     * 分页查询会员预约记录
     */
    List<Booking> getBookingsByMemberIdWithPaging(Integer memberId, Integer page, Integer pageSize);
    
    /**
     * 分页查询会员预约记录（带状态筛选）
     */
    List<Booking> getBookingsByMemberIdAndStatusWithPaging(Integer memberId, String status, Integer page, Integer pageSize);
    
    /**
     * 根据场地ID查询预约记录
     */
    List<Booking> getBookingsByCourtId(Integer courtId);
    
    /**
     * 检查时间冲突
     */
    boolean checkTimeConflict(Integer courtId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 检查时间冲突（排除指定预约）
     */
    boolean checkTimeConflictExcludeBooking(Integer courtId, Integer bookingId, 
                                           LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 更新预约状态
     */
    boolean updateBookingStatus(Integer bookingId, String status);
    
    /**
     * 取消预约
     */
    boolean cancelBooking(Integer bookingId, String cancelReason);
    
    /**
     * 更新预约信息
     */
    boolean updateBooking(Booking booking);
    
    /**
     * 更新支付状态
     */
    boolean updatePaymentStatus(Integer bookingId, String paymentStatus);
    
    /**
     * 查询所有预约记录（管理员用）
     */
    List<Booking> getAllBookings();
    
    /**
     * 根据日期查询预约记录
     */
    List<Booking> getBookingsByDate(String date);
    
    /**
     * 获取预约统计信息
     */
    Object getBookingStatistics();
    
    /**
     * 根据会员ID获取预约统计
     */
    Object getMemberBookingStatistics(Integer memberId);
    
    /**
     * 验证预约时间是否有效
     */
    boolean validateBookingTime(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 计算预约费用
     */
    java.math.BigDecimal calculateBookingAmount(Integer courtId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 根据会员ID和状态统计预约数量
     */
    int countBookingsByMemberIdAndStatus(Integer memberId, String status);
    
    /**
     * 根据会员ID和多个筛选条件查询预约记录（分页）
     */
    List<Booking> getBookingsByMemberIdWithFilters(Integer memberId, String status, String paymentStatus, String startDate, String endDate, Integer page, Integer pageSize);
    
    /**
     * 根据会员ID和多个筛选条件统计预约数量
     */
    int countBookingsByMemberIdWithFilters(Integer memberId, String status, String paymentStatus, String startDate, String endDate);
    
    /**
     * 获取即将开始的预约
     */
    List<Booking> getUpcomingBookings();
    
    /**
     * 获取今日预约统计数据
     */
    Object getTodayStatistics();
}