package com.example.mapper;

import com.example.entity.EventReview;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动评价数据访问层接口
 */
@Mapper
public interface EventReviewMapper {
    
    /**
     * 插入评价记录
     */
    @Insert("INSERT INTO event_reviews (enrollment_id, event_id, memberId, rating, review_content, " +
            "create_time, update_time, is_anonymous, status, like_count) " +
            "VALUES (#{enrollmentId}, #{eventId}, #{memberId}, #{rating}, #{reviewContent}, " +
            "#{createTime}, #{updateTime}, #{isAnonymous}, #{status}, #{likeCount})")
    @Options(useGeneratedKeys = true, keyProperty = "reviewId")
    int insertReview(EventReview review);
    
    /**
     * 根据评价ID查询评价
     */
    @Select("SELECT * FROM event_reviews WHERE review_id = #{reviewId}")
    EventReview selectReviewById(@Param("reviewId") Long reviewId);
    
    /**
     * 根据报名ID查询评价
     */
    @Select("SELECT * FROM event_reviews WHERE enrollment_id = #{enrollmentId}")
    EventReview selectReviewByEnrollmentId(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 根据活动ID查询所有评价
     */
    @Select("SELECT * FROM event_reviews WHERE event_id = #{eventId} AND status = 'published' " +
            "ORDER BY create_time DESC")
    List<EventReview> selectReviewsByEventId(@Param("eventId") Long eventId);
    
    /**
     * 根据会员ID查询评价
     */
    @Select("SELECT * FROM event_reviews WHERE memberId = #{memberId} ORDER BY create_time DESC")
    List<EventReview> selectReviewsByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 根据状态查询评价
     */
    @Select("SELECT * FROM event_reviews WHERE status = #{status} ORDER BY create_time DESC")
    List<EventReview> selectReviewsByStatus(@Param("status") String status);
    
    /**
     * 更新评价内容
     */
    @Update("UPDATE event_reviews SET rating = #{rating}, review_content = #{reviewContent}, " +
            "update_time = #{updateTime} WHERE review_id = #{reviewId}")
    int updateReview(@Param("reviewId") Long reviewId, @Param("rating") Integer rating,
                    @Param("reviewContent") String reviewContent, @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新评价状态
     */
    @Update("UPDATE event_reviews SET status = #{status}, update_time = #{updateTime} " +
            "WHERE review_id = #{reviewId}")
    int updateReviewStatus(@Param("reviewId") Long reviewId, @Param("status") String status,
                          @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新管理员回复
     */
    @Update("UPDATE event_reviews SET admin_reply = #{adminReply}, admin_reply_time = #{adminReplyTime}, " +
            "update_time = #{updateTime} WHERE review_id = #{reviewId}")
    int updateAdminReply(@Param("reviewId") Long reviewId, @Param("adminReply") String adminReply,
                        @Param("adminReplyTime") LocalDateTime adminReplyTime,
                        @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 更新点赞数
     */
    @Update("UPDATE event_reviews SET like_count = #{likeCount}, update_time = #{updateTime} " +
            "WHERE review_id = #{reviewId}")
    int updateLikeCount(@Param("reviewId") Long reviewId, @Param("likeCount") Integer likeCount,
                       @Param("updateTime") LocalDateTime updateTime);
    
    /**
     * 删除评价
     */
    @Delete("DELETE FROM event_reviews WHERE review_id = #{reviewId}")
    int deleteReview(@Param("reviewId") Long reviewId);
    
    /**
     * 统计活动评价总数
     */
    @Select("SELECT COUNT(*) FROM event_reviews WHERE event_id = #{eventId} AND status = 'published'")
    int countReviewsByEventId(@Param("eventId") Long eventId);
    
    /**
     * 统计会员评价总数
     */
    @Select("SELECT COUNT(*) FROM event_reviews WHERE memberId = #{memberId}")
    int countReviewsByMemberId(@Param("memberId") Long memberId);
    
    /**
     * 计算活动平均评分
     */
    @Select("SELECT AVG(rating) FROM event_reviews WHERE event_id = #{eventId} AND status = 'published'")
    Double calculateAverageRating(@Param("eventId") Long eventId);
    
    /**
     * 统计活动各评分等级数量
     */
    @Select("SELECT rating, COUNT(*) as count FROM event_reviews " +
            "WHERE event_id = #{eventId} AND status = 'published' " +
            "GROUP BY rating ORDER BY rating DESC")
    List<Object> countRatingDistribution(@Param("eventId") Long eventId);
    
    /**
     * 检查会员是否已评价某活动
     */
    @Select("SELECT COUNT(*) > 0 FROM event_reviews WHERE enrollment_id = #{enrollmentId}")
    boolean hasReviewed(@Param("enrollmentId") Long enrollmentId);
    
    /**
     * 分页查询评价
     */
    @Select("SELECT * FROM event_reviews WHERE 1=1 " +
            "<if test='eventId != null'> AND event_id = #{eventId}</if> " +
            "<if test='memberId != null'> AND memberId = #{memberId}</if> " +
            "<if test='status != null'> AND status = #{status}</if> " +
            "<if test='rating != null'> AND rating = #{rating}</if> " +
            "ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<EventReview> selectReviewsByPage(@Param("eventId") Long eventId, @Param("memberId") Long memberId,
                                         @Param("status") String status, @Param("rating") Integer rating,
                                         @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 统计评价总数
     */
    @Select("SELECT COUNT(*) FROM event_reviews WHERE 1=1 " +
            "<if test='eventId != null'> AND event_id = #{eventId}</if> " +
            "<if test='memberId != null'> AND memberId = #{memberId}</if> " +
            "<if test='status != null'> AND status = #{status}</if> " +
            "<if test='rating != null'> AND rating = #{rating}</if>")
    int countReviews(@Param("eventId") Long eventId, @Param("memberId") Long memberId,
                    @Param("status") String status, @Param("rating") Integer rating);
    
    /**
     * 查询热门评价（按点赞数排序）
     */
    @Select("SELECT * FROM event_reviews WHERE event_id = #{eventId} AND status = 'published' " +
            "ORDER BY like_count DESC, create_time DESC LIMIT #{limit}")
    List<EventReview> selectPopularReviews(@Param("eventId") Long eventId, @Param("limit") Integer limit);
    
    /**
     * 查询最新评价
     */
    @Select("SELECT * FROM event_reviews WHERE event_id = #{eventId} AND status = 'published' " +
            "ORDER BY create_time DESC LIMIT #{limit}")
    List<EventReview> selectLatestReviews(@Param("eventId") Long eventId, @Param("limit") Integer limit);
}