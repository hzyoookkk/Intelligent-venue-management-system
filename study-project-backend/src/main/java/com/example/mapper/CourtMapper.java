package com.example.mapper;

import com.example.entity.Court;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 场地Mapper接口
 */
@Mapper
public interface CourtMapper {
    
    /**
     * 查询所有场地
     */
    @Select("SELECT * FROM courts ORDER BY courtType, courtName")
    List<Court> findAllCourts();
    
    /**
     * 根据场地类型查询场地
     */
    @Select("SELECT * FROM courts WHERE courtType = #{courtType} AND status = 'available' ORDER BY courtName")
    List<Court> findCourtsByType(@Param("courtType") String courtType);
    
    /**
     * 根据场地ID查询场地
     */
    @Select("SELECT * FROM courts WHERE courtId = #{courtId}")
    Court findCourtById(@Param("courtId") Integer courtId);
    
    /**
     * 查询可用场地
     */
    @Select("SELECT * FROM courts WHERE status = 'available' ORDER BY courtType, courtName")
    List<Court> findAvailableCourts();
    
    /**
     * 根据场地类型和状态查询场地
     */
    @Select("SELECT * FROM courts WHERE courtType = #{courtType} AND status = #{status} ORDER BY courtName")
    List<Court> findCourtsByTypeAndStatus(@Param("courtType") String courtType, @Param("status") String status);
    
    /**
     * 创建场地
     */
    @Insert("INSERT INTO courts (courtName, courtType, status, description, hourlyRate, capacity, facilities) " +
            "VALUES (#{courtName}, #{courtType}, #{status}, #{description}, #{hourlyRate}, #{capacity}, #{facilities})")
    @Options(useGeneratedKeys = true, keyProperty = "courtId")
    int insertCourt(Court court);
    
    /**
     * 更新场地信息
     */
    @Update("UPDATE courts SET courtName = #{courtName}, courtType = #{courtType}, status = #{status}, " +
            "description = #{description}, hourlyRate = #{hourlyRate}, capacity = #{capacity}, " +
            "facilities = #{facilities}, updateTime = NOW() WHERE courtId = #{courtId}")
    int updateCourt(Court court);
    
    /**
     * 更新场地状态
     */
    @Update("UPDATE courts SET status = #{status}, updateTime = NOW() WHERE courtId = #{courtId}")
    int updateCourtStatus(@Param("courtId") Integer courtId, @Param("status") String status);
    
    /**
     * 删除场地
     */
    @Delete("DELETE FROM courts WHERE courtId = #{courtId}")
    int deleteCourt(@Param("courtId") Integer courtId);
    
    /**
     * 统计场地数量
     */
    @Select("SELECT COUNT(*) FROM courts")
    int countCourts();
    
    /**
     * 根据状态统计场地数量
     */
    @Select("SELECT COUNT(*) FROM courts WHERE status = #{status}")
    int countCourtsByStatus(@Param("status") String status);
    
    /**
     * 根据类型统计场地数量
     */
    @Select("SELECT COUNT(*) FROM courts WHERE courtType = #{courtType}")
    int countCourtsByType(@Param("courtType") String courtType);
}