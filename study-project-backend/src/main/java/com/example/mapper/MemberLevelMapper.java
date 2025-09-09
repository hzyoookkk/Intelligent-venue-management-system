package com.example.mapper;

import com.example.entity.MemberLevel;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface MemberLevelMapper {
    
    /**
     * 插入会员等级
     */
    @Insert("INSERT INTO member_levels (levelName, levelDescription, minPoints, maxPoints, discountRate, priorityBooking, freeBookingTimes, specialPrivileges, status, sortOrder, createTime, updateTime) " +
            "VALUES (#{levelName}, #{levelDescription}, #{minPoints}, #{maxPoints}, #{discountRate}, #{priorityBooking}, #{freeBookingTimes}, #{specialPrivileges}, #{status}, #{sortOrder}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "levelId")
    int insertMemberLevel(MemberLevel memberLevel);
    
    /**
     * 根据ID查询会员等级
     */
    @Select("SELECT * FROM member_levels WHERE levelId = #{levelId}")
    MemberLevel findMemberLevelById(@Param("levelId") Integer levelId);
    
    /**
     * 根据等级名称查询会员等级
     */
    @Select("SELECT * FROM member_levels WHERE levelName = #{levelName}")
    MemberLevel findMemberLevelByName(@Param("levelName") String levelName);
    
    /**
     * 查询所有启用的会员等级
     */
    @Select("SELECT * FROM member_levels WHERE status = 'active' ORDER BY sortOrder ASC")
    List<MemberLevel> findActiveMemberLevels();
    
    /**
     * 查询所有会员等级（管理员功能）
     */
    @Select("SELECT * FROM member_levels ORDER BY sortOrder ASC")
    List<MemberLevel> findAllMemberLevels();
    
    /**
     * 更新会员等级
     */
    @Update("UPDATE member_levels SET levelName = #{levelName}, levelDescription = #{levelDescription}, " +
            "minPoints = #{minPoints}, maxPoints = #{maxPoints}, discountRate = #{discountRate}, " +
            "priorityBooking = #{priorityBooking}, freeBookingTimes = #{freeBookingTimes}, " +
            "specialPrivileges = #{specialPrivileges}, status = #{status}, sortOrder = #{sortOrder}, " +
            "updateTime = #{updateTime} WHERE levelId = #{levelId}")
    int updateMemberLevel(MemberLevel memberLevel);
    
    /**
     * 删除会员等级
     */
    @Delete("DELETE FROM member_levels WHERE levelId = #{levelId}")
    int deleteMemberLevel(@Param("levelId") Integer levelId);
    
    /**
     * 更新会员等级状态
     */
    @Update("UPDATE member_levels SET status = #{status}, updateTime = NOW() WHERE levelId = #{levelId}")
    int updateMemberLevelStatus(@Param("levelId") Integer levelId, @Param("status") String status);
    
    /**
     * 根据积分查询应该的会员等级
     */
    @Select("SELECT * FROM member_levels WHERE status = 'active' AND minPoints <= #{points} " +
            "AND (maxPoints IS NULL OR maxPoints >= #{points}) ORDER BY minPoints DESC LIMIT 1")
    MemberLevel findLevelByPoints(@Param("points") Integer points);
    
    /**
     * 检查等级名称是否存在
     */
    @Select("SELECT COUNT(*) FROM member_levels WHERE levelName = #{levelName} AND levelId != #{excludeId}")
    int checkLevelNameExists(@Param("levelName") String levelName, @Param("excludeId") Integer excludeId);
    
    /**
     * 获取会员等级统计信息
     */
    @Select("SELECT ml.levelName, ml.levelDescription, ml.minPoints, ml.maxPoints, " +
            "ml.discountRate, ml.priorityBooking, ml.freeBookingTimes, " +
            "COUNT(m.memberId) as memberCount, " +
            "COALESCE(SUM(m.points), 0) as totalPoints " +
            "FROM member_levels ml " +
            "LEFT JOIN members m ON ml.levelName = m.level " +
            "WHERE ml.status = 'active' " +
            "GROUP BY ml.levelId, ml.levelName, ml.levelDescription, ml.minPoints, ml.maxPoints, ml.discountRate, ml.priorityBooking, ml.freeBookingTimes " +
            "ORDER BY ml.sortOrder")
    List<Map<String, Object>> getMemberLevelStatistics();
    
    /**
     * 插入会员等级升级记录
     */
    @Insert("INSERT INTO member_level_history (memberId, fromLevel, toLevel, upgradeReason, pointsAtUpgrade, upgradeTime) " +
            "VALUES (#{memberId}, #{fromLevel}, #{toLevel}, #{upgradeReason}, #{pointsAtUpgrade}, #{upgradeTime})")
    int insertLevelUpgradeHistory(@Param("memberId") Integer memberId, 
                                 @Param("fromLevel") String fromLevel,
                                 @Param("toLevel") String toLevel,
                                 @Param("upgradeReason") String upgradeReason,
                                 @Param("pointsAtUpgrade") Integer pointsAtUpgrade,
                                 @Param("upgradeTime") java.util.Date upgradeTime);
    
    /**
     * 查询会员的等级升级历史
     */
    @Select("SELECT * FROM member_level_history WHERE memberId = #{memberId} ORDER BY upgradeTime DESC")
    List<Map<String, Object>> getMemberLevelHistory(@Param("memberId") Integer memberId);
    
    /**
     * 查询所有等级升级历史（管理员功能）
     */
    @Select("SELECT mlh.*, m.username FROM member_level_history mlh " +
            "LEFT JOIN members m ON mlh.memberId = m.memberId " +
            "ORDER BY mlh.upgradeTime DESC")
    List<Map<String, Object>> getAllLevelUpgradeHistory();
}