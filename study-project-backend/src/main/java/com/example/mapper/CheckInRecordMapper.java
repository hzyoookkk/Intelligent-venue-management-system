package com.example.mapper;

import com.example.entity.CheckInRecord;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

@Mapper
public interface CheckInRecordMapper {
    
    /**
     * 插入签到记录
     */
    @Insert("INSERT INTO check_in_records (member_id, points_earned, consecutive_days, " +
            "check_in_type, is_consecutive, check_in_time, check_in_date) " +
            "VALUES (#{memberId}, #{pointsEarned}, #{consecutiveDays}, " +
            "#{checkInType}, #{isConsecutive}, #{checkInTime}, #{checkInDate})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insertCheckInRecord(CheckInRecord record);
    
    /**
     * 根据会员ID和日期查询签到记录
     */
    @Select("SELECT * FROM check_in_records WHERE member_id = #{memberId} " +
            "AND DATE(check_in_date) = DATE(#{date})")
    CheckInRecord findByMemberIdAndDate(@Param("memberId") Integer memberId, 
                                       @Param("date") Date date);
    
    /**
     * 获取会员最近的签到记录
     */
    @Select("SELECT * FROM check_in_records WHERE member_id = #{memberId} " +
            "ORDER BY check_in_time DESC LIMIT 1")
    CheckInRecord findLatestByMemberId(Integer memberId);
    
    /**
     * 获取会员的连续签到天数
     */
    @Select("SELECT COALESCE(MAX(consecutive_days), 0) FROM check_in_records " +
            "WHERE member_id = #{memberId}")
    Integer getMaxConsecutiveDays(Integer memberId);
    
    /**
     * 获取会员的签到记录列表
     */
    @Select("SELECT * FROM check_in_records WHERE member_id = #{memberId} " +
            "ORDER BY check_in_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<CheckInRecord> findByMemberId(@Param("memberId") Integer memberId,
                                      @Param("offset") Integer offset,
                                      @Param("limit") Integer limit);
    
    /**
     * 统计会员总签到次数
     */
    @Select("SELECT COUNT(*) FROM check_in_records WHERE member_id = #{memberId}")
    Integer countByMemberId(Integer memberId);
    
    /**
     * 统计会员本月签到次数
     */
    @Select("SELECT COUNT(*) FROM check_in_records WHERE member_id = #{memberId} " +
            "AND YEAR(check_in_date) = YEAR(CURDATE()) " +
            "AND MONTH(check_in_date) = MONTH(CURDATE())")
    Integer countThisMonthByMemberId(Integer memberId);
}