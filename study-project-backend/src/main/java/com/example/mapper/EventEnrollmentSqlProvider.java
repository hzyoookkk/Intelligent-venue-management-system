package com.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.jdbc.SQL;

/**
 * EventEnrollment SQL Provider
 * 提供动态SQL支持
 */
public class EventEnrollmentSqlProvider {
    
    /**
     * 分页查询报名记录的动态SQL
     */
    public String selectEnrollmentsByPage(@Param("eventId") Long eventId, 
                                         @Param("memberId") Long memberId,
                                         @Param("status") String status,
                                         @Param("approvalStatus") String approvalStatus,
                                         @Param("offset") Integer offset, 
                                         @Param("limit") Integer limit) {
        return new SQL() {{
            SELECT("ee.*, e.name as eventName, e.description as description, e.location as location, e.start_time as startTime, e.end_time as endTime, e.fee as fee, e.event_type as eventType, ee.status as enrollmentStatus");
            FROM("event_enrollments ee");
            LEFT_OUTER_JOIN("events e ON ee.event_id = e.event_id");
            
            if (eventId != null) {
                WHERE("ee.event_id = #{eventId}");
            }
            
            if (memberId != null) {
                WHERE("ee.memberId = #{memberId}");
            }
            
            if (status != null && !status.trim().isEmpty()) {
                WHERE("ee.status = #{status}");
            }
            
            if (approvalStatus != null && !approvalStatus.trim().isEmpty()) {
                WHERE("ee.approval_status = #{approvalStatus}");
            }
            
            ORDER_BY("ee.enrollment_time DESC");
        }}.toString() + " LIMIT #{offset}, #{limit}";
    }
    
    /**
     * 统计报名记录总数的动态SQL
     */
    public String countEnrollments(@Param("eventId") Long eventId, 
                                  @Param("memberId") Long memberId,
                                  @Param("status") String status, 
                                  @Param("approvalStatus") String approvalStatus) {
        return new SQL() {{
            SELECT("COUNT(*)");
            FROM("event_enrollments");
            
            if (eventId != null) {
                WHERE("event_id = #{eventId}");
            }
            
            if (memberId != null) {
                WHERE("memberId = #{memberId}");
            }
            
            if (status != null && !status.trim().isEmpty()) {
                WHERE("status = #{status}");
            }
            
            if (approvalStatus != null && !approvalStatus.trim().isEmpty()) {
                WHERE("approval_status = #{approvalStatus}");
            }
        }}.toString();
    }
}