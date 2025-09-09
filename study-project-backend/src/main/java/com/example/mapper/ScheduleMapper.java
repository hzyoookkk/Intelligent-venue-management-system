package com.example.mapper;

import com.example.entity.Schedule;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 排课数据访问层接口
 */
@Mapper
public interface ScheduleMapper {
    
    /**
     * 插入排课记录
     */
    @Insert("INSERT INTO schedules (course_id, course_name, instructor_name, schedule_date, start_time, end_time, " +
            "location, capacity, current_enrollments, status, create_time, update_time) " +
            "VALUES (#{courseId}, #{courseName}, #{instructorName}, #{scheduleDate}, #{startTime}, #{endTime}, " +
            "#{location}, #{capacity}, #{currentEnrollments}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "scheduleId")
    int insertSchedule(Schedule schedule);
    
    /**
     * 根据排课ID查询排课
     */
    @Select("SELECT * FROM schedules WHERE schedule_id = #{scheduleId}")
    Schedule selectScheduleById(@Param("scheduleId") Long scheduleId);
    
    /**
     * 更新排课信息
     */
    @Update("UPDATE schedules SET course_id = #{courseId}, course_name = #{courseName}, " +
            "instructor_name = #{instructorName}, schedule_date = #{scheduleDate}, start_time = #{startTime}, end_time = #{endTime}, " +
            "location = #{location}, capacity = #{capacity}, " +
            "update_time = #{updateTime} WHERE schedule_id = #{scheduleId}")
    int updateSchedule(Schedule schedule);
    
    /**
     * 更新排课状态
     */
    @Update("UPDATE schedules SET status = #{status}, update_time = #{updateTime} WHERE schedule_id = #{scheduleId}")
    int updateScheduleStatus(@Param("scheduleId") Long scheduleId, @Param("status") String status, 
                            @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新排课报名人数
     */
    @Update("UPDATE schedules SET current_enrollments = #{count}, update_time = #{updateTime} " +
            "WHERE schedule_id = #{scheduleId}")
    int updateScheduleEnrollmentCount(@Param("scheduleId") Long scheduleId, @Param("count") Integer count,
                                     @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 取消排课
     */
    @Update("UPDATE schedules SET status = 'cancelled', cancellation_reason = #{reason}, " +
            "update_time = #{updateTime} WHERE schedule_id = #{scheduleId}")
    int cancelSchedule(@Param("scheduleId") Long scheduleId, @Param("reason") String reason,
                      @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除排课
     */
    @Delete("DELETE FROM schedules WHERE schedule_id = #{scheduleId}")
    int deleteSchedule(@Param("scheduleId") Long scheduleId);
    
    /**
     * 分页查询排课列表
     */
    @Select("<script>" +
            "SELECT * FROM schedules WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='courseId != null'>AND course_id = #{courseId}</if> " +
            "<if test='date != null'>AND schedule_date = #{date}</if> " +
            "ORDER BY schedule_date ASC, start_time ASC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Schedule> selectSchedulesByPage(@Param("status") String status, @Param("courseId") Long courseId,
                                        @Param("date") LocalDate date, @Param("offset") Integer offset,
                                        @Param("size") Integer size);
    
    /**
     * 根据课程ID查询排课
     */
    @Select("SELECT * FROM schedules WHERE course_id = #{courseId} ORDER BY schedule_date ASC, start_time ASC")
    List<Schedule> selectSchedulesByCourse(@Param("courseId") Long courseId);
    
    /**
     * 根据日期查询排课
     */
    @Select("SELECT * FROM schedules WHERE schedule_date = #{date} AND status IN ('scheduled', 'ongoing') " +
            "ORDER BY start_time ASC")
    List<Schedule> selectSchedulesByDate(@Param("date") LocalDate date);
    
    /**
     * 查询日期范围内的排课
     */
    @Select("SELECT * FROM schedules WHERE schedule_date BETWEEN #{startDate} AND #{endDate} " +
            "AND status IN ('scheduled', 'ongoing') ORDER BY schedule_date ASC, start_time ASC")
    List<Schedule> selectSchedulesByDateRange(@Param("startDate") LocalDate startDate, 
                                             @Param("endDate") LocalDate endDate);
    
    /**
     * 查询即将开始的排课
     */
    @Select("SELECT * FROM schedules WHERE status = 'scheduled' " +
            "AND schedule_date = #{today} AND start_time > #{currentTime} " +
            "ORDER BY start_time ASC LIMIT #{limit}")
    List<Schedule> selectUpcomingSchedules(@Param("today") LocalDate today, 
                                          @Param("currentTime") String currentTime,
                                          @Param("limit") Integer limit);
    
    /**
     * 查询正在进行的排课
     */
    @Select("SELECT * FROM schedules WHERE status = 'ongoing' " +
            "AND schedule_date = #{today} ORDER BY start_time ASC")
    List<Schedule> selectOngoingSchedules(@Param("today") LocalDate today);
    
    /**
     * 统计排课数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM schedules WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='courseId != null'>AND course_id = #{courseId}</if> " +
            "<if test='date != null'>AND schedule_date = #{date}</if> " +
            "</script>")
    int countSchedules(@Param("status") String status, @Param("courseId") Long courseId,
                      @Param("date") LocalDate date);
    
    /**
     * 检查时间冲突
     */
    @Select("SELECT COUNT(*) FROM schedules WHERE schedule_date = #{date} " +
            "AND location = #{location} AND status IN ('scheduled', 'ongoing') " +
            "AND ((start_time <= #{startTime} AND end_time > #{startTime}) " +
            "OR (start_time < #{endTime} AND end_time >= #{endTime}) " +
            "OR (start_time >= #{startTime} AND end_time <= #{endTime}))")
    int checkTimeConflict(@Param("date") LocalDate date, @Param("location") String location,
                         @Param("startTime") String startTime, @Param("endTime") String endTime);
}