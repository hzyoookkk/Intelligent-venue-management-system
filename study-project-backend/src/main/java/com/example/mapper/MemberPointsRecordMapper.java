package com.example.mapper;

import com.example.entity.MemberPointsRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MemberPointsRecordMapper {
    
    /**
     * 插入积分记录
     */
    @Insert("INSERT INTO member_points_records (memberId, changeType, pointsChange, pointsBefore, pointsAfter, description, relatedOrderId, createTime) " +
            "VALUES (#{memberId}, #{changeType}, #{pointsChange}, #{pointsBefore}, #{pointsAfter}, #{description}, #{relatedOrderId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insertPointsRecord(MemberPointsRecord record);
    
    /**
     * 根据会员ID查询积分记录
     */
    @Select("SELECT * FROM member_points_records WHERE memberId = #{memberId} ORDER BY createTime DESC")
    List<MemberPointsRecord> findRecordsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 根据会员ID和变动类型查询积分记录
     */
    @Select("SELECT * FROM member_points_records WHERE memberId = #{memberId} AND changeType = #{changeType} ORDER BY createTime DESC")
    List<MemberPointsRecord> findRecordsByMemberIdAndType(@Param("memberId") Integer memberId, @Param("changeType") String changeType);
    
    /**
     * 查询所有积分记录（管理员功能）
     */
    @Select("SELECT mpr.*, m.username FROM member_points_records mpr " +
            "LEFT JOIN members m ON mpr.memberId = m.memberId " +
            "ORDER BY mpr.createTime DESC")
    List<MemberPointsRecord> findAllRecords();
    
    /**
     * 根据记录ID查询积分记录
     */
    @Select("SELECT * FROM member_points_records WHERE recordId = #{recordId}")
    MemberPointsRecord findRecordById(@Param("recordId") Integer recordId);
    
    /**
     * 根据订单ID查询积分记录
     */
    @Select("SELECT * FROM member_points_records WHERE relatedOrderId = #{orderId}")
    List<MemberPointsRecord> findRecordsByOrderId(@Param("orderId") String orderId);
    
    /**
     * 统计会员总获得积分
     */
    @Select("SELECT COALESCE(SUM(pointsChange), 0) FROM member_points_records " +
            "WHERE memberId = #{memberId} AND changeType = 'earn'")
    Integer getTotalEarnedPoints(@Param("memberId") Integer memberId);
    
    /**
     * 统计会员总消费积分
     */
    @Select("SELECT COALESCE(SUM(ABS(pointsChange)), 0) FROM member_points_records " +
            "WHERE memberId = #{memberId} AND changeType = 'spend'")
    Integer getTotalSpentPoints(@Param("memberId") Integer memberId);
    
    /**
     * 删除会员的所有积分记录（级联删除时使用）
     */
    @Delete("DELETE FROM member_points_records WHERE memberId = #{memberId}")
    int deleteRecordsByMemberId(@Param("memberId") Integer memberId);
    
    /**
     * 分页查询会员积分记录
     */
    @Select("SELECT * FROM member_points_records WHERE memberId = #{memberId} " +
            "ORDER BY createTime DESC LIMIT #{offset}, #{limit}")
    List<MemberPointsRecord> findRecordsByMemberIdWithPaging(
            @Param("memberId") Integer memberId, 
            @Param("offset") Integer offset, 
            @Param("limit") Integer limit);
    
    /**
     * 统计会员积分记录总数
     */
    @Select("SELECT COUNT(*) FROM member_points_records WHERE memberId = #{memberId}")
    Integer countRecordsByMemberId(@Param("memberId") Integer memberId);
}