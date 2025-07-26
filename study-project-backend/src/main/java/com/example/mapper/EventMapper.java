package com.example.mapper;

import com.example.entity.Event;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动数据访问层接口
 */
@Mapper
public interface EventMapper {
    
    /**
     * 插入活动记录
     */
    @Insert("INSERT INTO events (name, description, location, start_time, end_time, capacity, fee, " +
            "status, event_type, registration_deadline, requirements, contact_info, image_url, tags, " +
            "points_reward, organizer_id, max_participants, creator_id, " +
            "create_time, update_time, current_enrollments, requires_approval) " +
            "VALUES (#{name}, #{description}, #{location}, #{startTime}, #{endTime}, #{capacity}, #{fee}, " +
            "#{status}, #{eventType}, #{registrationDeadline}, #{requirements}, #{contactInfo}, #{imageUrl}, #{tags}, " +
            "#{pointsReward}, #{organizerId}, #{maxParticipants}, #{creatorId}, " +
            "#{createTime}, #{updateTime}, #{currentEnrollments}, #{requiresApproval})")
    @Options(useGeneratedKeys = true, keyProperty = "eventId")
    int insertEvent(Event event);
    
    /**
     * 根据活动ID查询活动
     */
    @Select("SELECT * FROM events WHERE event_id = #{eventId}")
    Event selectEventById(@Param("eventId") Long eventId);
    
    /**
     * 更新活动信息
     */
    @Update("UPDATE events SET name = #{name}, description = #{description}, location = #{location}, " +
            "start_time = #{startTime}, end_time = #{endTime}, capacity = #{capacity}, fee = #{fee}, " +
            "event_type = #{eventType}, registration_deadline = #{registrationDeadline}, " +
            "requirements = #{requirements}, contact_info = #{contactInfo}, image_url = #{imageUrl}, " +
            "tags = #{tags}, points_reward = #{pointsReward}, organizer_id = #{organizerId}, " +
            "max_participants = #{maxParticipants}, requires_approval = #{requiresApproval}, " +
            "update_time = #{updateTime} WHERE event_id = #{eventId}")
    int updateEvent(Event event);
    
    /**
     * 更新活动状态
     */
    @Update("UPDATE events SET status = #{status}, update_time = #{updateTime} WHERE event_id = #{eventId}")
    int updateEventStatus(@Param("eventId") Long eventId, @Param("status") String status, 
                         @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除活动
     */
    @Delete("DELETE FROM events WHERE event_id = #{eventId}")
    int deleteEvent(@Param("eventId") Long eventId);
    
    /**
     * 分页查询活动列表
     */
    @Select("<script>" +
            "SELECT * FROM events WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='eventType != null and eventType != \"\"'>AND event_type = #{eventType}</if> " +
            "<if test='creatorId != null'>AND creator_id = #{creatorId}</if> " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<Event> selectEventsByPage(@Param("status") String status, @Param("eventType") String eventType,
                                  @Param("creatorId") Long creatorId, @Param("offset") Integer offset,
                                  @Param("size") Integer size);
    
    /**
     * 搜索活动
     */
    @Select("SELECT * FROM events WHERE (name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR location LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND status IN ('published', 'ongoing') " +
            "ORDER BY start_time ASC")
    List<Event> searchEvents(@Param("keyword") String keyword);
    
    /**
     * 查询即将开始的活动
     */
    @Select("SELECT * FROM events WHERE status = 'published' " +
            "AND start_time BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY start_time ASC")
    List<Event> selectUpcomingEvents(@Param("startTime") LocalDateTime startTime, 
                                    @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询正在进行的活动
     */
    @Select("SELECT * FROM events WHERE status = 'ongoing' " +
            "AND #{currentTime} BETWEEN start_time AND end_time " +
            "ORDER BY start_time ASC")
    List<Event> selectOngoingEvents(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 查询热门活动
     */
    @Select("SELECT * FROM events WHERE status IN ('published', 'ongoing') " +
            "ORDER BY current_enrollments DESC, start_time ASC LIMIT #{limit}")
    List<Event> selectPopularEvents(@Param("limit") Integer limit);
    
    /**
     * 更新活动报名人数
     */
    @Update("UPDATE events SET current_enrollments = #{count}, update_time = #{updateTime} " +
            "WHERE event_id = #{eventId}")
    int updateEventEnrollmentCount(@Param("eventId") Long eventId, @Param("count") Integer count,
                                  @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 统计活动数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM events WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='eventType != null and eventType != \"\"'>AND event_type = #{eventType}</if> " +
            "<if test='creatorId != null'>AND creator_id = #{creatorId}</if>" +
            "</script>")
    int countEvents(@Param("status") String status, @Param("eventType") String eventType,
                   @Param("creatorId") Long creatorId);
    
    /**
     * 查询有积分奖励的活动（Activity模块兼容）
     */
    @Select("SELECT * FROM events WHERE points_reward > 0 ORDER BY create_time DESC")
    List<Event> selectActivitiesWithPoints();
    
    /**
     * 根据组织者ID查询活动
     */
    @Select("SELECT * FROM events WHERE organizer_id = #{organizerId} ORDER BY create_time DESC")
    List<Event> selectEventsByOrganizer(@Param("organizerId") Long organizerId);
    
    /**
     * 根据状态查询活动
     */
    @Select("SELECT * FROM events WHERE status = #{status} ORDER BY create_time DESC")
    List<Event> selectEventsByStatus(@Param("status") String status);
    
    /**
     * 根据类型查询活动
     */
    @Select("SELECT * FROM events WHERE event_type = #{type} ORDER BY create_time DESC")
    List<Event> selectEventsByType(@Param("type") String type);
    
    /**
     * 更新活动当前报名人数
     */
    @Update("UPDATE events SET current_enrollments = #{currentEnrollments}, update_time = #{updateTime} " +
            "WHERE event_id = #{eventId}")
    int updateCurrentEnrollments(@Param("eventId") Long eventId, 
                                @Param("currentEnrollments") Integer currentEnrollments,
                                @Param("updateTime") LocalDateTime updateTime);
}