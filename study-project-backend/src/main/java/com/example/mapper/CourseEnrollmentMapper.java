package com.example.mapper;

import com.example.entity.CourseEnrollment;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程报名数据访问层接口
 */
@Mapper
public interface CourseEnrollmentMapper {
    
    /**
     * 插入报名记录
     */
    @Insert("INSERT INTO course_enrollments (schedule_id, member_id, member_username, course_name, instructor_name, " +
            "enrollment_status, enrollment_time, create_time, update_time) " +
            "VALUES (#{scheduleId}, #{memberId}, #{memberUsername}, #{courseName}, #{instructorName}, " +
            "#{enrollmentStatus}, #{enrollmentTime}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "enrollmentId")
    int insertEnrollment(CourseEnrollment enrollment);
    
    /**
     * 根据报名ID查询报名
     */
    @Select("SELECT * FROM course_enrollments WHERE enrollment_id = #{enrollmentId}")
    CourseEnrollment selectEnrollmentById(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 更新报名状态
     */
    @Update("UPDATE course_enrollments SET enrollment_status = #{status}, update_time = #{updateTime} " +
            "WHERE enrollment_id = #{enrollmentId}")
    int updateEnrollmentStatus(@Param("enrollmentId") Long enrollmentId, @Param("status") String status,
                              @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 签到
     */
    @Update("UPDATE course_enrollments SET enrollment_status = 'checked_in', checkin_time = #{checkInTime}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int checkIn(@Param("enrollmentId") Long enrollmentId, @Param("checkInTime") LocalDateTime checkInTime,
               @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 完成课程
     */
    @Update("UPDATE course_enrollments SET enrollment_status = 'completed', completion_time = #{completionTime}, " +
            "update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int completeCourse(@Param("enrollmentId") Long enrollmentId, @Param("completionTime") LocalDateTime completionTime,
                      @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 取消报名
     */
    @Update("UPDATE course_enrollments SET enrollment_status = 'cancelled', cancellation_time = #{cancellationTime}, " +
            "cancellation_reason = #{reason}, update_time = #{updateTime} WHERE enrollment_id = #{enrollmentId}")
    int cancelEnrollment(@Param("enrollmentId") Long enrollmentId, @Param("cancellationTime") LocalDateTime cancellationTime,
                        @Param("reason") String reason, @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除报名记录
     */
    @Delete("DELETE FROM course_enrollments WHERE enrollment_id = #{enrollmentId}")
    int deleteEnrollment(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 分页查询报名列表
     */
    @Select("<script>" +
            "SELECT * FROM course_enrollments WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND enrollment_status = #{status}</if> " +
            "<if test='memberId != null'>AND member_id = #{memberId}</if> " +
            "<if test='scheduleId != null'>AND schedule_id = #{scheduleId}</if> " +
            "ORDER BY enrollment_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<CourseEnrollment> selectEnrollmentsByPage(@Param("status") String status, @Param("memberId") Long memberId,
                                                   @Param("scheduleId") Long scheduleId, @Param("offset") Integer offset,
                                                   @Param("size") Integer size);
    
    /**
     * 根据会员ID查询报名记录
     */
    @Select("SELECT * FROM course_enrollments WHERE member_id = #{memberId} ORDER BY enrollment_time DESC")
    List<CourseEnrollment> selectEnrollmentsByMember(@Param("memberId") Long memberId);
    
    /**
     * 根据排课ID查询报名记录
     */
    @Select("SELECT * FROM course_enrollments WHERE schedule_id = #{scheduleId} ORDER BY enrollment_time ASC")
    List<CourseEnrollment> selectEnrollmentsBySchedule(@Param("scheduleId") Long scheduleId);
    
    /**
     * 检查是否已报名
     */
    @Select("SELECT COUNT(*) FROM course_enrollments WHERE schedule_id = #{scheduleId} AND member_id = #{memberId} " +
            "AND enrollment_status IN ('enrolled', 'checked_in', 'completed')")
    int checkEnrollmentExists(@Param("scheduleId") Long scheduleId, @Param("memberId") Long memberId);
    
    /**
     * 统计排课的报名人数
     */
    @Select("SELECT COUNT(*) FROM course_enrollments WHERE schedule_id = #{scheduleId} " +
            "AND enrollment_status IN ('enrolled', 'checked_in', 'completed')")
    int countEnrollmentsBySchedule(@Param("scheduleId") Long scheduleId);
    
    /**
     * 统计会员的报名数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM course_enrollments WHERE member_id = #{memberId} " +
            "<if test='status != null and status != \"\"'>AND enrollment_status = #{status}</if>" +
            "</script>")
    int countEnrollmentsByMember(@Param("memberId") Long memberId, @Param("status") String status);
    
    /**
     * 查询会员即将到来的课程
     */
    @Select("SELECT e.* FROM course_enrollments e " +
            "JOIN schedules s ON e.schedule_id = s.schedule_id " +
            "WHERE e.member_id = #{memberId} AND e.enrollment_status = 'enrolled' " +
            "AND s.status = 'scheduled' AND s.schedule_date >= CURDATE() " +
            "ORDER BY s.schedule_date ASC, s.start_time ASC")
    List<CourseEnrollment> selectUpcomingEnrollmentsByMember(@Param("memberId") Long memberId);
    
    /**
     * 查询会员历史课程
     */
    @Select("SELECT e.* FROM course_enrollments e " +
            "JOIN schedules s ON e.schedule_id = s.schedule_id " +
            "WHERE e.member_id = #{memberId} AND e.enrollment_status IN ('completed', 'cancelled') " +
            "ORDER BY e.update_time DESC")
    List<CourseEnrollment> selectHistoryEnrollmentsByMember(@Param("memberId") Long memberId);
    
    /**
     * 查询需要签到的报名记录
     */
    @Select("SELECT e.* FROM course_enrollments e " +
            "JOIN schedules s ON e.schedule_id = s.schedule_id " +
            "WHERE e.enrollment_status = 'enrolled' AND s.status = 'ongoing' " +
            "ORDER BY s.start_time ASC")
    List<CourseEnrollment> selectEnrollmentsForCheckIn();
    
    /**
     * 查询用户的课程报名列表
     */
    @Select("<script>" +
            "SELECT e.*, s.schedule_date as date, s.start_time, s.end_time, c.course_name, c.course_type " +
            "FROM course_enrollments e " +
            "JOIN schedules s ON e.schedule_id = s.schedule_id " +
            "JOIN courses c ON s.course_id = c.course_id " +
            "WHERE e.member_id = #{memberId} " +
            "<if test='enrollmentStatus != null and enrollmentStatus != &quot;&quot;'>AND e.enrollment_status = #{enrollmentStatus}</if> " +
            "<if test='courseType != null and courseType != &quot;&quot;'>AND c.course_type = #{courseType}</if> " +
            "ORDER BY s.schedule_date DESC, s.start_time DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<CourseEnrollment> selectMyEnrollments(java.util.Map<String, Object> params);
    
    /**
     * 统计用户的课程报名数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) " +
            "FROM course_enrollments e " +
            "JOIN schedules s ON e.schedule_id = s.schedule_id " +
            "JOIN courses c ON s.course_id = c.course_id " +
            "WHERE e.member_id = #{memberId} " +
            "<if test='enrollmentStatus != null and enrollmentStatus != &quot;&quot;'>AND e.enrollment_status = #{enrollmentStatus}</if> " +
            "<if test='courseType != null and courseType != &quot;&quot;'>AND c.course_type = #{courseType}</if>" +
            "</script>")
    int countMyEnrollments(java.util.Map<String, Object> params);
}