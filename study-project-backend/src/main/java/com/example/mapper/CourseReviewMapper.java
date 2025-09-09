package com.example.mapper;

import com.example.entity.CourseReview;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 课程评价数据访问层接口
 */
@Mapper
public interface CourseReviewMapper {
    
    /**
     * 插入评价记录
     */
    @Insert("INSERT INTO reviews (enrollment_id, member_id, member_username, course_id, course_name, " +
            "coach_name, rating, review_content, tags, anonymous, status, create_time, update_time) " +
            "VALUES (#{enrollmentId}, #{memberId}, #{memberUsername}, #{courseId}, #{courseName}, " +
            "#{coachName}, #{rating}, #{reviewContent}, #{tags}, #{anonymous}, #{status}, " +
            "#{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "reviewId")
    int insertReview(CourseReview review);
    
    /**
     * 根据评价ID查询评价
     */
    @Select("SELECT * FROM reviews WHERE review_id = #{reviewId}")
    CourseReview selectReviewById(@Param("reviewId") Long reviewId);
    
    /**
     * 更新评价信息
     */
    @Update("UPDATE reviews SET rating = #{rating}, review_content = #{reviewContent}, " +
            "tags = #{tags}, anonymous = #{anonymous}, update_time = #{updateTime} " +
            "WHERE review_id = #{reviewId}")
    int updateReview(CourseReview review);
    
    /**
     * 更新评价状态
     */
    @Update("UPDATE reviews SET status = #{status}, update_time = #{updateTime} " +
            "WHERE review_id = #{reviewId}")
    int updateReviewStatus(@Param("reviewId") Long reviewId, @Param("status") String status,
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除评价
     */
    @Delete("DELETE FROM reviews WHERE review_id = #{reviewId}")
    int deleteReview(@Param("reviewId") Long reviewId);
    
    /**
     * 分页查询评价列表
     */
    @Select("<script>" +
            "SELECT * FROM reviews WHERE 1=1 " +
            "<if test='status != null and status != \"\"'>AND status = #{status}</if> " +
            "<if test='courseId != null'>AND course_id = #{courseId}</if> " +
            "<if test='memberId != null'>AND member_id = #{memberId}</if> " +
            "<if test='rating != null'>AND rating = #{rating}</if> " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<CourseReview> selectReviewsByPage(@Param("status") String status, @Param("courseId") Long courseId,
                                          @Param("memberId") Long memberId, @Param("rating") Integer rating,
                                          @Param("offset") Integer offset, @Param("size") Integer size);
    
    /**
     * 根据课程ID查询评价
     */
    @Select("SELECT * FROM reviews WHERE course_id = #{courseId} AND status = 'approved' " +
            "ORDER BY create_time DESC")
    List<CourseReview> selectReviewsByCourse(@Param("courseId") Long courseId);
    
    /**
     * 根据会员ID查询评价
     */
    @Select("SELECT * FROM reviews WHERE member_id = #{memberId} ORDER BY create_time DESC")
    List<CourseReview> selectReviewsByMember(@Param("memberId") Long memberId);
    
    /**
     * 根据报名ID查询评价
     */
    @Select("SELECT * FROM reviews WHERE enrollment_id = #{enrollmentId}")
    CourseReview selectReviewByEnrollment(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 检查是否已评价
     */
    @Select("SELECT COUNT(*) FROM reviews WHERE enrollment_id = #{enrollmentId}")
    int checkReviewExists(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 统计课程评价数量
     */
    @Select("SELECT COUNT(*) FROM reviews WHERE course_id = #{courseId} AND status = 'approved'")
    int countReviewsByCourse(@Param("courseId") Long courseId);
    
    /**
     * 计算课程平均评分
     */
    @Select("SELECT AVG(rating) FROM reviews WHERE course_id = #{courseId} AND status = 'approved'")
    Double calculateAverageRating(@Param("courseId") Long courseId);
    
    /**
     * 统计各评分等级数量
     */
    @Select("SELECT rating, COUNT(*) as count FROM reviews " +
            "WHERE course_id = #{courseId} AND status = 'approved' " +
            "GROUP BY rating ORDER BY rating DESC")
    List<Object> countRatingDistribution(@Param("courseId") Long courseId);
    
    /**
     * 查询最新评价
     */
    @Select("SELECT * FROM reviews WHERE status = 'approved' " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<CourseReview> selectLatestReviews(@Param("limit") Integer limit);
    
    /**
     * 查询高分评价
     */
    @Select("SELECT * FROM reviews WHERE rating >= #{minRating} AND status = 'approved' " +
            "ORDER BY rating DESC, create_time DESC LIMIT #{limit}")
    List<CourseReview> selectHighRatingReviews(@Param("minRating") Integer minRating, @Param("limit") Integer limit);
    
    /**
     * 查询待审核评价
     */
    @Select("SELECT * FROM reviews WHERE status = 'pending' ORDER BY create_time ASC")
    List<CourseReview> selectPendingReviews();
    
    /**
     * 根据标签查询评价
     */
    @Select("SELECT * FROM reviews WHERE tags LIKE CONCAT('%', #{tag}, '%') " +
            "AND status = 'approved' ORDER BY create_time DESC")
    List<CourseReview> selectReviewsByTag(@Param("tag") String tag);
    
    /**
     * 统计会员评价数量
     */
    @Select("SELECT COUNT(*) FROM reviews WHERE member_id = #{memberId}")
    int countReviewsByMember(@Param("memberId") Long memberId);
}