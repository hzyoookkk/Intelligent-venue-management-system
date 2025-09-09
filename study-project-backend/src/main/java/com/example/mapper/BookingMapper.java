package com.example.mapper;

import com.example.entity.Booking;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约Mapper接口
 */
@Mapper
public interface BookingMapper {
    
    /**
     * 创建预约
     */
    @Insert("INSERT INTO bookings (courtId, memberId, startTime, endTime, status, " +
            "totalAmount, paymentStatus, remarks, bookingTime) VALUES (#{courtId}, #{memberId}, #{startTime}, " +
            "#{endTime}, #{status}, #{totalAmount}, #{paymentStatus}, #{remarks}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "bookingId")
    int insertBooking(Booking booking);
    
    /**
     * 根据预约ID查询预约
     */
    @Select("SELECT b.*, c.courtName, c.courtType, m.username as memberUsername " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "LEFT JOIN members m ON b.memberId = m.memberId " +
            "WHERE b.bookingId = #{bookingId}")
    Booking findBookingById(@Param("bookingId") Integer bookingId);
    
    /**
     * 根据会员ID查询预约记录
     */
    @Select("SELECT b.*, c.courtName, c.courtType " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "WHERE b.memberId = #{memberId} " +
            "ORDER BY b.bookingTime DESC")
    List<Booking> findBookingsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 分页查询会员预约记录
     */
    @Select("SELECT b.*, c.courtName, c.courtType " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "WHERE b.memberId = #{memberId} " +
            "ORDER BY b.bookingTime DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<Booking> findBookingsByMemberIdWithPaging(@Param("memberId") Integer memberId, 
                                                   @Param("offset") Integer offset, 
                                                   @Param("pageSize") Integer pageSize);
    
    /**
     * 分页查询会员预约记录（带状态筛选）
     */
    @Select("SELECT b.*, c.courtName, c.courtType " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "WHERE b.memberId = #{memberId} AND b.status = #{status} " +
            "ORDER BY b.bookingTime DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<Booking> findBookingsByMemberIdAndStatusWithPaging(@Param("memberId") Integer memberId, 
                                                           @Param("status") String status,
                                                           @Param("offset") Integer offset, 
                                                           @Param("pageSize") Integer pageSize);
    
    /**
     * 根据会员ID和状态查询预约记录
     */
    @Select("SELECT b.*, c.courtName, c.courtType " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "WHERE b.memberId = #{memberId} AND b.status = #{status} " +
            "ORDER BY b.bookingTime DESC")
    List<Booking> findBookingsByMemberIdAndStatus(@Param("memberId") Integer memberId, @Param("status") String status);
    
    /**
     * 根据场地ID查询预约记录
     */
    @Select("SELECT b.*, c.courtName, c.courtType, m.username as memberUsername " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "LEFT JOIN members m ON b.memberId = m.memberId " +
            "WHERE b.courtId = #{courtId} " +
            "ORDER BY b.startTime")
    List<Booking> findBookingsByCourtId(@Param("courtId") Integer courtId);
    
    /**
     * 查询指定时间段内的预约冲突
     */
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE courtId = #{courtId} " +
            "AND status IN ('upcoming', 'ongoing', '待确认', '已确认', '进行中') " +
            "AND ((startTime <= #{startTime} AND endTime > #{startTime}) " +
            "OR (startTime < #{endTime} AND endTime >= #{endTime}) " +
            "OR (startTime >= #{startTime} AND endTime <= #{endTime}))")
    int checkTimeConflict(@Param("courtId") Integer courtId, 
                         @Param("startTime") LocalDateTime startTime, 
                         @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询指定时间段内的预约冲突（排除指定预约ID）
     */
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE courtId = #{courtId} " +
            "AND bookingId != #{bookingId} " +
            "AND status IN ('upcoming', 'ongoing', '待确认', '已确认', '进行中') " +
            "AND ((startTime <= #{startTime} AND endTime > #{startTime}) " +
            "OR (startTime < #{endTime} AND endTime >= #{endTime}) " +
            "OR (startTime >= #{startTime} AND endTime <= #{endTime}))")
    int checkTimeConflictExcludeBooking(@Param("courtId") Integer courtId, 
                                       @Param("bookingId") Integer bookingId,
                                       @Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);
    
    /**
     * 更新预约状态
     */
    @Update("UPDATE bookings SET status = #{status} WHERE bookingId = #{bookingId}")
    int updateBookingStatus(@Param("bookingId") Integer bookingId, @Param("status") String status);
    
    /**
     * 取消预约
     */
    @Update("UPDATE bookings SET status = '已取消', cancelTime = NOW(), cancelReason = #{cancelReason} " +
            "WHERE bookingId = #{bookingId}")
    int cancelBooking(@Param("bookingId") Integer bookingId, @Param("cancelReason") String cancelReason);
    
    /**
     * 更新预约信息
     */
    @Update("UPDATE bookings SET startTime = #{startTime}, endTime = #{endTime}, " +
            "estimatedPeople = #{estimatedPeople}, totalAmount = #{totalAmount}, " +
            "remarks = #{remarks} WHERE bookingId = #{bookingId}")
    int updateBooking(Booking booking);
    
    /**
     * 更新支付状态
     */
    @Update("UPDATE bookings SET paymentStatus = #{paymentStatus} WHERE bookingId = #{bookingId}")
    int updatePaymentStatus(@Param("bookingId") Integer bookingId, @Param("paymentStatus") String paymentStatus);
    
    /**
     * 查询所有预约记录（管理员用）
     */
    @Select("SELECT b.*, c.courtName, c.courtType, m.username as memberUsername " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "LEFT JOIN members m ON b.memberId = m.memberId " +
            "ORDER BY b.bookingTime DESC")
    List<Booking> findAllBookings();
    
    /**
     * 根据日期查询预约记录
     */
    @Select("SELECT b.*, c.courtName, c.courtType, m.username as memberUsername " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "LEFT JOIN members m ON b.memberId = m.memberId " +
            "WHERE DATE(b.startTime) = #{date} " +
            "ORDER BY b.startTime")
    List<Booking> findBookingsByDate(@Param("date") String date);
    
    /**
     * 统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings")
    int countBookings();
    
    /**
     * 根据状态统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings WHERE status = #{status}")
    int countBookingsByStatus(@Param("status") String status);
    
    /**
     * 根据会员ID统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings WHERE memberId = #{memberId}")
    int countBookingsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 根据场地ID统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings WHERE courtId = #{courtId}")
    int countBookingsByCourtId(@Param("courtId") Integer courtId);
    
    /**
     * 根据会员ID和状态统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings WHERE memberId = #{memberId} AND status = #{status}")
    int countBookingsByMemberIdAndStatus(@Param("memberId") Integer memberId, @Param("status") String status);
    
    /**
     * 根据会员ID和多个筛选条件查询预约记录（分页）
     */
    @Select("SELECT b.*, c.courtName, c.courtType " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "WHERE b.memberId = #{memberId} " +
            "ORDER BY b.bookingTime DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<Booking> getBookingsByMemberIdWithFilters(@Param("memberId") Integer memberId, 
                                                   @Param("status") String status,
                                                   @Param("paymentStatus") String paymentStatus,
                                                   @Param("startDate") String startDate,
                                                   @Param("endDate") String endDate,
                                                   @Param("pageSize") Integer pageSize, 
                                                   @Param("offset") Integer offset);
    
    /**
     * 根据会员ID和多个筛选条件统计预约数量
     */
    @Select("SELECT COUNT(*) FROM bookings WHERE memberId = #{memberId}")
    int countBookingsByMemberIdWithFilters(@Param("memberId") Integer memberId, 
                                          @Param("status") String status,
                                          @Param("paymentStatus") String paymentStatus,
                                          @Param("startDate") String startDate,
                                          @Param("endDate") String endDate);

    // 查询即将开始的预约（未来2小时内）
    @Select("SELECT b.*, c.courtName, c.courtType, m.username as memberUsername " +
            "FROM bookings b " +
            "LEFT JOIN courts c ON b.courtId = c.courtId " +
            "LEFT JOIN members m ON b.memberId = m.memberId " +
            "WHERE b.status IN ('已确认', 'confirmed') " +
            "AND b.startTime BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL 2 HOUR) " +
            "ORDER BY b.startTime ASC " +
            "LIMIT 10")
    List<Booking> findUpcomingBookings();

    // 查询今日预约总数
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE()")
    int countTodayBookings();

    // 查询今日收入
    @Select("SELECT COALESCE(SUM(totalAmount), 0) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE() " +
            "AND paymentStatus = '已支付'")
    double getTodayRevenue();
    
    /**
     * 获取今日预约总数
     */
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE()")
    int getTodayBookingCount();
    
    /**
     * 获取今日已完成预约数
     */
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE() " +
            "AND status IN ('已完成', 'completed')")
    int getTodayCompletedBookingCount();
    
    /**
     * 获取今日取消预约数
     */
    @Select("SELECT COUNT(*) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE() " +
            "AND status IN ('已取消', 'cancelled')")
    int getTodayCancelledBookingCount();
    
    /**
     * 获取今日收入（BigDecimal版本）
     */
    @Select("SELECT COALESCE(SUM(totalAmount), 0) FROM bookings " +
            "WHERE DATE(startTime) = CURDATE() " +
            "AND paymentStatus = '已支付'")
    java.math.BigDecimal getTodayRevenueBigDecimal();
}