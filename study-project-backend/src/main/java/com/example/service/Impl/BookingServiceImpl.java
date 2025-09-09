package com.example.service.Impl;

import com.example.entity.Booking;
import com.example.entity.Court;
import com.example.mapper.BookingMapper;
import com.example.mapper.CourtMapper;
import com.example.service.BookingService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约服务实现类
 */
@Service
public class BookingServiceImpl implements BookingService {
    
    @Resource
    private BookingMapper bookingMapper;
    
    @Resource
    private CourtMapper courtMapper;
    
    @Override
    public boolean createBooking(Booking booking) {
        if (booking == null || booking.getCourtId() == null || booking.getMemberId() == null 
            || booking.getStartTime() == null || booking.getEndTime() == null) {
            return false;
        }
        
        // 验证预约时间
        if (!validateBookingTime(booking.getStartTime(), booking.getEndTime())) {
            return false;
        }
        
        // 检查时间冲突
        if (checkTimeConflict(booking.getCourtId(), booking.getStartTime(), booking.getEndTime())) {
            return false;
        }
        
        // 计算费用
        BigDecimal amount = calculateBookingAmount(booking.getCourtId(), booking.getStartTime(), booking.getEndTime());
        booking.setTotalAmount(amount);
        
        // 设置默认值
        if (booking.getStatus() == null) {
            booking.setStatus("upcoming");
        }
        if (booking.getPaymentStatus() == null) {
            booking.setPaymentStatus("unpaid");
        }
        if (booking.getEstimatedPeople() == null) {
            booking.setEstimatedPeople(1);
        }
        
        try {
            return bookingMapper.insertBooking(booking) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public Booking getBookingById(Integer bookingId) {
        if (bookingId == null) {
            return null;
        }
        return bookingMapper.findBookingById(bookingId);
    }
    
    @Override
    public List<Booking> getBookingsByMemberId(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        return bookingMapper.findBookingsByMemberId(memberId);
    }
    
    @Override
    public List<Booking> getBookingsByMemberIdAndStatus(Integer memberId, String status) {
        if (memberId == null) {
            return null;
        }
        if (status == null || "all".equals(status)) {
            return getBookingsByMemberId(memberId);
        }
        return bookingMapper.findBookingsByMemberIdAndStatus(memberId, status);
    }
    
    @Override
    public List<Booking> getBookingsByMemberIdWithPaging(Integer memberId, Integer page, Integer pageSize) {
        if (memberId == null || page == null || pageSize == null) {
            return null;
        }
        
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        try {
            return bookingMapper.findBookingsByMemberIdWithPaging(memberId, offset, pageSize);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public List<Booking> getBookingsByMemberIdAndStatusWithPaging(Integer memberId, String status, Integer page, Integer pageSize) {
        if (memberId == null || page == null || pageSize == null) {
            return null;
        }
        
        // 计算偏移量
        int offset = (page - 1) * pageSize;
        
        try {
            if (status == null || "all".equals(status)) {
                return bookingMapper.findBookingsByMemberIdWithPaging(memberId, offset, pageSize);
            }
            return bookingMapper.findBookingsByMemberIdAndStatusWithPaging(memberId, status, offset, pageSize);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public List<Booking> getBookingsByCourtId(Integer courtId) {
        if (courtId == null) {
            return null;
        }
        return bookingMapper.findBookingsByCourtId(courtId);
    }
    
    @Override
    public boolean checkTimeConflict(Integer courtId, LocalDateTime startTime, LocalDateTime endTime) {
        if (courtId == null || startTime == null || endTime == null) {
            return true; // 参数无效，视为冲突
        }
        
        try {
            int conflictCount = bookingMapper.checkTimeConflict(courtId, startTime, endTime);
            return conflictCount > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true; // 查询异常，视为冲突
        }
    }
    
    @Override
    public boolean checkTimeConflictExcludeBooking(Integer courtId, Integer bookingId, 
                                                  LocalDateTime startTime, LocalDateTime endTime) {
        if (courtId == null || bookingId == null || startTime == null || endTime == null) {
            return true; // 参数无效，视为冲突
        }
        
        try {
            int conflictCount = bookingMapper.checkTimeConflictExcludeBooking(courtId, bookingId, startTime, endTime);
            return conflictCount > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true; // 查询异常，视为冲突
        }
    }
    
    @Override
    public boolean updateBookingStatus(Integer bookingId, String status) {
        if (bookingId == null || status == null) {
            return false;
        }
        
        // 验证状态值
        if (!"upcoming".equals(status) && !"ongoing".equals(status) 
            && !"completed".equals(status) && !"cancelled".equals(status)) {
            return false;
        }
        
        try {
            return bookingMapper.updateBookingStatus(bookingId, status) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean cancelBooking(Integer bookingId, String cancelReason) {
        if (bookingId == null) {
            return false;
        }
        
        // 检查预约是否存在且可以取消
        Booking booking = getBookingById(bookingId);
        if (booking == null || "cancelled".equals(booking.getStatus()) || "completed".equals(booking.getStatus())) {
            return false;
        }
        
        try {
            return bookingMapper.cancelBooking(bookingId, cancelReason) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updateBooking(Booking booking) {
        if (booking == null || booking.getBookingId() == null) {
            return false;
        }
        
        // 验证预约时间
        if (!validateBookingTime(booking.getStartTime(), booking.getEndTime())) {
            return false;
        }
        
        // 检查时间冲突（排除当前预约）
        if (checkTimeConflictExcludeBooking(booking.getCourtId(), booking.getBookingId(), 
                                          booking.getStartTime(), booking.getEndTime())) {
            return false;
        }
        
        // 重新计算费用
        BigDecimal amount = calculateBookingAmount(booking.getCourtId(), booking.getStartTime(), booking.getEndTime());
        booking.setTotalAmount(amount);
        
        try {
            return bookingMapper.updateBooking(booking) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean updatePaymentStatus(Integer bookingId, String paymentStatus) {
        if (bookingId == null || paymentStatus == null) {
            return false;
        }
        
        // 验证支付状态值
        if (!"unpaid".equals(paymentStatus) && !"paid".equals(paymentStatus) && !"refunded".equals(paymentStatus)) {
            return false;
        }
        
        try {
            return bookingMapper.updatePaymentStatus(bookingId, paymentStatus) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public List<Booking> getAllBookings() {
        return bookingMapper.findAllBookings();
    }
    
    @Override
    public List<Booking> getBookingsByDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            return null;
        }
        return bookingMapper.findBookingsByDate(date);
    }
    
    @Override
    public Object getBookingStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 总预约数
            statistics.put("totalBookings", bookingMapper.countBookings());
            
            // 各状态预约数
            statistics.put("upcomingBookings", bookingMapper.countBookingsByStatus("upcoming"));
            statistics.put("ongoingBookings", bookingMapper.countBookingsByStatus("ongoing"));
            statistics.put("completedBookings", bookingMapper.countBookingsByStatus("completed"));
            statistics.put("cancelledBookings", bookingMapper.countBookingsByStatus("cancelled"));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return statistics;
    }
    
    @Override
    public Object getMemberBookingStatistics(Integer memberId) {
        if (memberId == null) {
            return null;
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 会员总预约数
            statistics.put("totalBookings", bookingMapper.countBookingsByMemberId(memberId));
            
            // 获取会员的预约记录
            List<Booking> bookings = getBookingsByMemberId(memberId);
            
            // 统计各状态数量
            long upcomingCount = bookings.stream().filter(b -> "upcoming".equals(b.getStatus())).count();
            long completedCount = bookings.stream().filter(b -> "completed".equals(b.getStatus())).count();
            long cancelledCount = bookings.stream().filter(b -> "cancelled".equals(b.getStatus())).count();
            
            statistics.put("upcomingBookings", upcomingCount);
            statistics.put("completedBookings", completedCount);
            statistics.put("cancelledBookings", cancelledCount);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return statistics;
    }
    
    @Override
    public boolean validateBookingTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        
        // 结束时间必须晚于开始时间
        if (!endTime.isAfter(startTime)) {
            return false;
        }
        
        // 预约时间不能是过去时间
        if (startTime.isBefore(LocalDateTime.now())) {
            return false;
        }
        
        // 预约时长不能超过8小时
        Duration duration = Duration.between(startTime, endTime);
        if (duration.toHours() > 8) {
            return false;
        }
        
        return true;
    }
    
    @Override
    public BigDecimal calculateBookingAmount(Integer courtId, LocalDateTime startTime, LocalDateTime endTime) {
        if (courtId == null || startTime == null || endTime == null) {
            return BigDecimal.ZERO;
        }
        
        try {
            // 获取场地信息
            Court court = courtMapper.findCourtById(courtId);
            if (court == null || court.getHourlyRate() == null) {
                return BigDecimal.ZERO;
            }
            
            // 计算时长（小时）
            Duration duration = Duration.between(startTime, endTime);
            long hours = duration.toHours();
            if (duration.toMinutes() % 60 > 0) {
                hours++; // 不足一小时按一小时计算
            }
            
            // 计算总费用
            return court.getHourlyRate().multiply(BigDecimal.valueOf(hours));
            
        } catch (Exception e) {
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public int countBookingsByMemberIdAndStatus(Integer memberId, String status) {
        if (memberId == null) {
            return 0;
        }
        
        try {
            if (status == null || "all".equals(status)) {
                return bookingMapper.countBookingsByMemberId(memberId);
            }
            return bookingMapper.countBookingsByMemberIdAndStatus(memberId, status);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override
    public List<Booking> getBookingsByMemberIdWithFilters(Integer memberId, String status, String paymentStatus, String startDate, String endDate, Integer page, Integer pageSize) {
        try {
            if (memberId == null) {
                throw new IllegalArgumentException("会员ID不能为空");
            }
            
            // 计算偏移量
            int offset = (page - 1) * pageSize;
            
            return bookingMapper.getBookingsByMemberIdWithFilters(memberId, status, paymentStatus, startDate, endDate, pageSize, offset);
        } catch (Exception e) {
            e.printStackTrace();
            return List.of(); // 返回空列表而不是null
        }
    }

    @Override
    public int countBookingsByMemberIdWithFilters(Integer memberId, String status, String paymentStatus, String startDate, String endDate) {
        try {
            if (memberId == null) {
                throw new IllegalArgumentException("会员ID不能为空");
            }
            return bookingMapper.countBookingsByMemberIdWithFilters(memberId, status, paymentStatus, startDate, endDate);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    @Override
    public List<Booking> getUpcomingBookings() {
        return bookingMapper.findUpcomingBookings();
    }
    
    @Override
    public Object getTodayStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取今日预约总数
        int todayBookingCount = bookingMapper.getTodayBookingCount();
        statistics.put("todayBookingCount", todayBookingCount);
        
        // 获取今日已完成预约数
        int todayCompletedCount = bookingMapper.getTodayCompletedBookingCount();
        statistics.put("todayCompletedCount", todayCompletedCount);
        
        // 获取今日取消预约数
        int todayCancelledCount = bookingMapper.getTodayCancelledBookingCount();
        statistics.put("todayCancelledCount", todayCancelledCount);
        
        // 获取今日收入
        BigDecimal todayRevenue = bookingMapper.getTodayRevenueBigDecimal();
        statistics.put("todayRevenue", todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
        
        return statistics;
    }
}