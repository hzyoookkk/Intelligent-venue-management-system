package com.example.mapper;

import com.example.entity.Course;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程数据访问层接口
 */
@Mapper
public interface CourseMapper {
    
    /**
     * 插入课程记录
     */
    @Insert("INSERT INTO courses (course_name, description, instructor_id, location, capacity, price, " +
            "course_type, difficulty_level, duration, status, image_url, requirements, " +
            "points_reward, creator_id, create_time, update_time) " +
            "VALUES (#{name}, #{description}, #{coachId}, #{location}, #{capacity}, #{price}, " +
            "#{courseType}, #{difficulty}, #{duration}, #{status}, #{imageUrl}, #{requirements}, " +
            "#{pointsReward}, #{creatorId}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "courseId")
    int insertCourse(Course course);
    
    /**
     * 根据课程ID查询课程
     */
    @Select("SELECT * FROM courses WHERE course_id = #{courseId}")
    @Results({
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "name", column = "course_name"),
        @Result(property = "coachId", column = "instructor_id"),
        @Result(property = "difficulty", column = "difficulty_level")
    })
    Course selectCourseById(@Param("courseId") Long courseId);
    

    
    /**
     * 更新课程信息
     */
    @Update("UPDATE courses SET course_name = #{name}, description = #{description}, instructor_id = #{coachId}, " +
            "location = #{location}, capacity = #{capacity}, price = #{price}, " +
            "course_type = #{courseType}, difficulty_level = #{difficulty}, " +
            "duration = #{duration}, image_url = #{imageUrl}, " +
            "requirements = #{requirements}, points_reward = #{pointsReward}, " +
            "update_time = #{updateTime} WHERE course_id = #{courseId}")
    int updateCourse(Course course);
    
    /**
     * 更新课程状态
     */
    @Update("UPDATE courses SET status = #{status}, update_time = #{updateTime} WHERE course_id = #{courseId}")
    int updateCourseStatus(@Param("courseId") Long courseId, @Param("status") String status, 
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除课程
     */
    @Delete("DELETE FROM courses WHERE course_id = #{courseId}")
    int deleteCourse(@Param("courseId") Long courseId);
    
    /**
     * 分页查询课程列表
     */
    @Select("<script>" +
            "SELECT * FROM courses WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='courseType != null and courseType != \"\"'>AND course_type = #{courseType}</if> " +
            "<if test='difficulty != null and difficulty != \"\"'>AND difficulty_level = #{difficulty}</if> " +
            "<if test='creatorId != null'>AND creator_id = #{creatorId}</if> " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    @Results({
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "name", column = "course_name"),
        @Result(property = "coachId", column = "instructor_id"),
        @Result(property = "difficulty", column = "difficulty_level")
    })
    List<Course> selectCoursesByPage(@Param("status") String status, @Param("courseType") String courseType,
                                    @Param("difficulty") String difficulty, @Param("creatorId") Long creatorId,
                                    @Param("offset") Integer offset, @Param("size") Integer size);
    
    /**
     * 搜索课程
     */
    @Select("SELECT * FROM courses WHERE (course_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR location LIKE CONCAT('%', #{keyword}, '%')) " +
            "AND status = 'active' " +
            "ORDER BY create_time DESC")
    @Results({
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "name", column = "course_name"),
        @Result(property = "coachId", column = "instructor_id"),
        @Result(property = "difficulty", column = "difficulty_level")
    })
    List<Course> searchCourses(@Param("keyword") String keyword);
    
    /**
     * 查询热门课程
     */
    @Select("SELECT * FROM courses WHERE status = 'active' " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    @Results({
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "name", column = "course_name"),
        @Result(property = "coachId", column = "instructor_id"),
        @Result(property = "difficulty", column = "difficulty_level")
    })
    List<Course> selectPopularCourses(@Param("limit") Integer limit);
    
    /**
     * 统计课程数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM courses WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='courseType != null and courseType != \"\"'>AND course_type = #{courseType}</if> " +
            "<if test='difficulty != null and difficulty != \"\"'>AND difficulty_level = #{difficulty}</if>" +
            "<if test='creatorId != null'>AND creator_id = #{creatorId}</if>" +
            "</script>")
    int countCourses(@Param("status") String status, @Param("courseType") String courseType,
                    @Param("difficulty") String difficulty, @Param("creatorId") Long creatorId);
    
    /**
     * 根据教练ID查询课程
     */
    @Select("SELECT * FROM courses WHERE instructor_id = #{coachId} ORDER BY create_time DESC")
    @Results({
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "name", column = "course_name"),
        @Result(property = "coachId", column = "instructor_id"),
        @Result(property = "difficulty", column = "difficulty_level")
    })
    List<Course> selectCoursesByCoach(@Param("coachId") Long coachId);
    
    /**
     * 根据状态查询课程
     */
    @Select("SELECT * FROM courses WHERE status = #{status} ORDER BY create_time DESC")
    List<Course> selectCoursesByStatus(@Param("status") String status);
    
    /**
     * 根据类型查询课程
     */
    @Select("SELECT * FROM courses WHERE course_type = #{type} ORDER BY create_time DESC")
    List<Course> selectCoursesByType(@Param("type") String type);
    
    /**
     * 根据难度查询课程
     */
    @Select("SELECT * FROM courses WHERE difficulty_level = #{level} ORDER BY create_time DESC")
    List<Course> selectCoursesByDifficulty(@Param("level") String level);
    
    /**
     * 查询有积分奖励的课程
     */
    @Select("SELECT * FROM courses WHERE points_reward > 0 AND status = 'active' ORDER BY create_time DESC")
    List<Course> selectCoursesWithPoints();
}