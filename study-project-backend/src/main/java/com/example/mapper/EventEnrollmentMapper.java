package com.example.mapper;

import com.example.entity.EventEnrollment;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动报名数据访问层接口
 */
@Mapper
public interface EventEnrollmentMapper {
    
    /**
     * 插入报名记录
     */
    @Insert("INSERT INTO event_enrollments (event_id, memberId, status, enrollment_time, " +
            "approval_status, create_time, update_time, points_earned, rating, feedback) " +
            "VALUES (#{eventId}, #{memberId}, #{status}, #{enrollmentTime}, " +
            "#{approvalStatus}, #{createTime}, #{updateTime}, #{pointsEarned}, #{rating}, #{feedback})")
    @Options(useGeneratedKeys = true, keyProperty = "enrollmentId")
    int insertEnrollment(EventEnrollment enrollment);
    
    /**
     * 根据报名ID查询报名记录
     */
    @Select("SELECT * FROM event_enrollments WHERE enrollment_id = #{enrollmentId}")
    EventEnrollment selectEnrollmentById(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 根据活动ID和会员ID查询报名记录
     */
    @Select("SELECT * FROM event_enrollments WHERE event_id = #{eventId} AND memberId = #{memberId}")
    EventEnrollment selectEnrollmentByEventAndMember(@Param("eventId") Long eventId, 
                                                    @Param("memberId") Long memberId);
    
    /**
     * 根据活动ID查询所有报名记录
     */
    @Select("SELECT * FROM event_enrollments WHERE event_id = #{eventId} ORDER BY enrollment_time ASC")
    List<EventEnrollment> selectEnrollmentsByEventId(@Param("eventId") Long eventId);
    
    /**
     * 根据会员ID查询报名记录（包含活动信息）
     */
    @Select("SELECT ee.enrollment_id, ee.event_id, ee.memberId, ee.status, ee.enrollment_time, " +
            "ee.check_in_time, ee.completion_time, ee.cancellation_time, ee.cancellation_reason, " +
            "ee.approval_status, ee.approval_time, ee.approval_remarks, ee.create_time, ee.update_time, " +
            "ee.points_earned, ee.attendance_time, ee.rating, ee.feedback, " +
            "e.name as eventName, e.event_type as eventType, e.start_time as eventStartTime, " +
            "e.end_time as eventEndTime, e.location as eventLocation, e.fee as eventFee, " +
            "e.points_reward as pointsReward, e.description as eventDescription, " +
            "ee.status as enrollmentStatus " +
            "FROM event_enrollments ee " +
            "LEFT JOIN events e ON ee.event_id = e.event_id " +
            "WHERE ee.memberId = #{memberId} ORDER BY ee.enrollment_time DESC")
    List<EventEnrollment> selectEnrollmentsByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 根据状态查询报名记录
     */
    @Select("SELECT * FROM event_enrollments WHERE status = #{status} ORDER BY enrollment_time DESC")
    List<EventEnrollment> selectEnrollmentsByStatus(@Param("status") String status);
    
    /**
     * 根据审核状态查询报名记录
     */
    @Select("SELECT * FROM event_enrollments WHERE approval_status = #{approvalStatus} " +
            "ORDER BY enrollment_time DESC")
    List<EventEnrollment> selectEnrollmentsByApprovalStatus(@Param("approvalStatus") String approvalStatus);
    
    /**
     * 更新报名状态
     */
    @Update("UPDATE event_enrollments SET status = #{status}, update_time = #{updateTime} " +
            "WHERE enrollment_id = #{enrollmentId}")
    int updateEnrollmentStatus(@Param("enrollmentId") Long enrollmentId, @Param("status") String status,
                              @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新签到信息
     */
    @Update("UPDATE event_enrollments SET status = 'checkedIn', check_in_time = #{checkInTime}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updateCheckInInfo(@Param("enrollmentId") Long enrollmentId, 
                         @Param("checkInTime") LocalDateTime checkInTime,
                         @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新完成信息
     */
    @Update("UPDATE event_enrollments SET status = 'completed', completion_time = #{completionTime}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updateCompletionInfo(@Param("enrollmentId") Long enrollmentId, 
                            @Param("completionTime") LocalDateTime completionTime,
                            @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新取消信息
     */
    @Update("UPDATE event_enrollments SET status = 'cancelled', cancellation_time = #{cancellationTime}, " +
            "cancellation_reason = #{cancellationReason}, update_time = #{updateTime} " +
            "WHERE enrollment_id = #{enrollmentId}")
    int updateCancellationInfo(@Param("enrollmentId") Long enrollmentId, 
                              @Param("cancellationTime") LocalDateTime cancellationTime,
                              @Param("cancellationReason") String cancellationReason,
                              @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新审核信息
     */
    @Update("UPDATE event_enrollments SET approval_status = #{approvalStatus}, " +
            "approval_time = #{approvalTime}, approval_remarks = #{approvalRemarks}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updateApprovalInfo(@Param("enrollmentId") Long enrollmentId, 
                          @Param("approvalStatus") String approvalStatus,
                          @Param("approvalTime") LocalDateTime approvalTime,
                          @Param("approvalRemarks") String approvalRemarks,
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除报名记录
     */
    @Delete("DELETE FROM event_enrollments WHERE enrollment_id = #{enrollmentId}")
    int deleteEnrollment(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 统计活动报名人数
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE event_id = #{eventId} " +
            "AND status IN ('enrolled', 'checkedIn', 'completed')")
    int countEnrollmentsByEventId(@Param("eventId") Long eventId);
    
    /**
     * 统计活动实际参加人数（已签到）
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE event_id = #{eventId} " +
            "AND status IN ('checkedIn', 'completed')")
    int countCheckedInByEventId(@Param("eventId") Long eventId);
    
    /**
     * 统计会员参与活动总数
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE memberId = #{memberId} " +
            "AND status IN ('enrolled', 'checkedIn', 'completed')")
    int countEnrollmentsByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 统计会员实际参加活动总数
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE memberId = #{memberId} " +
            "AND status IN ('checkedIn', 'completed')")
    int countCompletedByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 检查会员是否已报名某活动
     */
    @Select("SELECT COUNT(*) > 0 FROM event_enrollments WHERE event_id = #{eventId} " +
            "AND memberId = #{memberId} AND status != 'cancelled'")
    boolean isEnrolled(@Param("eventId") Long eventId, @Param("memberId") Long memberId);
    
    /**
     * 分页查询报名记录
     */
    @SelectProvider(type = EventEnrollmentSqlProvider.class, method = "selectEnrollmentsByPage")
    List<EventEnrollment> selectEnrollmentsByPage(@Param("eventId") Long eventId, 
                                                 @Param("memberId") Long memberId,
                                                 @Param("status") String status,
                                                 @Param("approvalStatus") String approvalStatus,
                                                 @Param("offset") Integer offset, 
                                                 @Param("limit") Integer limit);
    
    /**
     * 统计报名记录总数
     */
    @SelectProvider(type = EventEnrollmentSqlProvider.class, method = "countEnrollments")
    int countEnrollments(@Param("eventId") Long eventId, @Param("memberId") Long memberId,
                        @Param("status") String status, @Param("approvalStatus") String approvalStatus);
    
    /**
     * 统计所有报名记录总数
     */
    @Select("SELECT COUNT(*) FROM event_enrollments")
    int countAllEnrollments();
    
    /**
     * 根据状态统计报名数量
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE status = #{status}")
    int countEnrollmentsByStatus(@Param("status") String status);
    
    /**
     * 根据审核状态统计报名数量
     */
    @Select("SELECT COUNT(*) FROM event_enrollments WHERE approval_status = #{approvalStatus}")
    int countEnrollmentsByApprovalStatus(@Param("approvalStatus") String approvalStatus);
    
    /**
     * 更新积分信息（Activity模块兼容）
     */
    @Update("UPDATE event_enrollments SET points_earned = #{pointsEarned}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updatePointsEarned(@Param("enrollmentId") Long enrollmentId, 
                          @Param("pointsEarned") Integer pointsEarned,
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新评价信息（Activity模块兼容）
     */
    @Update("UPDATE event_enrollments SET rating = #{rating}, feedback = #{feedback}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updateRatingAndFeedback(@Param("enrollmentId") Long enrollmentId, 
                               @Param("rating") Integer rating,
                               @Param("feedback") String feedback,
                               @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新签到时间（Activity模块兼容）
     */
    @Update("UPDATE event_enrollments SET attendance_time = #{attendanceTime}, " +
            "status = 'checkedIn', update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int updateAttendanceTime(@Param("enrollmentId") Long enrollmentId, 
                            @Param("attendanceTime") LocalDateTime attendanceTime,
                            @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 统计会员获得的总积分
     */
    @Select("SELECT COALESCE(SUM(points_earned), 0) FROM event_enrollments WHERE memberId = #{memberId}")
    int sumPointsByMemberId(@Param("memberId") Long memberId);
}