package com.example.service;

import com.example.entity.Event;
import com.example.entity.EventEnrollment;
import com.example.entity.EventReview;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 活动管理服务接口
 */
public interface EventManagementService {
    
    // ==================== 活动管理 ====================
    
    /**
     * 创建活动
     */
    Event createEvent(Event event);
    
    /**
     * 更新活动信息
     */
    Event updateEvent(Event event);

    /**
     * 发布活动
     */
    boolean publishEvent(Long eventId);
    
    /**
     * 取消活动
     */
    boolean cancelEvent(Long eventId, String reason);
    
    /**
     * 删除活动
     */
    boolean deleteEvent(Long eventId);
    
    /**
     * 根据ID获取活动详情
     */
    Event getEventById(Long eventId);
    
    /**
     * 获取活动列表
     */
    List<Event> getEventList(String status, String eventType, Long creatorId, Integer page, Integer size);
    
    /**
     * 搜索活动
     */
    List<Event> searchEvents(String keyword);
    
    /**
     * 获取即将开始的活动
     */
    List<Event> getUpcomingEvents();
    
    /**
     * 获取正在进行的活动
     */
    List<Event> getOngoingEvents();
    
    /**
     * 获取热门活动
     */
    List<Event> getPopularEvents(Integer limit);
    
    /**
     * 获取活动统计信息
     */
    Map<String, Object> getEventStatistics(Long eventId);
    
    // ==================== 活动报名管理 ====================
    
    /**
     * 会员报名活动
     */
    EventEnrollment enrollEvent(Long eventId, Long memberId);
    
    /**
     * 取消报名
     */
    boolean cancelEnrollment(Long enrollmentId, String reason);
    
    /**
     * 活动签到
     */
    boolean checkInEvent(Long enrollmentId);
    
    /**
     * 完成活动
     */
    boolean completeEvent(Long enrollmentId);
    
    /**
     * 审核报名
     */
    boolean approveEnrollment(Long enrollmentId, boolean approved, String remarks);
    
    /**
     * 获取活动报名列表
     */
    List<EventEnrollment> getEventEnrollments(Long eventId, String status, String approvalStatus, 
                                             Integer page, Integer size);
    
    /**
     * 获取会员报名记录
     */
    List<EventEnrollment> getMemberEnrollments(Long memberId, String status, Integer page, Integer size);
    
    /**
     * 获取所有报名记录
     */
    List<EventEnrollment> getAllEnrollments(String status, String approvalStatus, Integer page, Integer size);
    
    /**
     * 检查会员是否已报名
     */
    boolean isEnrolled(Long eventId, Long memberId);
    
    /**
     * 获取报名统计信息
     */
    Map<String, Object> getEnrollmentStatistics(Long eventId);
    
    /**
     * 获取全局报名统计信息
     */
    Map<String, Object> getEnrollmentStatistics();
    
    /**
     * 获取会员活动统计信息
     */
    Map<String, Object> getMemberEventStatistics(Long memberId);
    
    // ==================== 活动评价管理 ====================
    
    /**
     * 创建活动评价
     */
    EventReview createEventReview(Long enrollmentId, Integer rating, String reviewContent, Boolean isAnonymous);
    
    /**
     * 更新评价
     */
    EventReview updateEventReview(Long reviewId, Integer rating, String reviewContent);
    
    /**
     * 删除评价
     */
    boolean deleteEventReview(Long reviewId);
    
    /**
     * 管理员回复评价
     */
    boolean replyToReview(Long reviewId, String adminReply);
    
    /**
     * 点赞评价
     */
    boolean likeReview(Long reviewId);
    
    /**
     * 取消点赞
     */
    boolean unlikeReview(Long reviewId);
    
    /**
     * 隐藏/显示评价
     */
    boolean toggleReviewVisibility(Long reviewId, String status);
    
    /**
     * 获取活动评价列表
     */
    List<EventReview> getEventReviews(Long eventId, Integer rating, String sortBy, Integer page, Integer size);
    
    /**
     * 获取会员评价记录
     */
    List<EventReview> getMemberReviews(Long memberId, Integer page, Integer size);
    
    /**
     * 检查会员是否已评价
     */
    boolean hasReviewed(Long enrollmentId);
    
    /**
     * 获取活动评价统计
     */
    Map<String, Object> getReviewStatistics(Long eventId);
    
    // ==================== 系统管理 ====================
    
    /**
     * 获取活动类型列表
     */
    List<String> getEventTypes();
    
    /**
     * 获取活动状态列表
     */
    List<String> getEventStatuses();
    
    /**
     * 获取报名状态列表
     */
    List<String> getEnrollmentStatuses();
    
    /**
     * 获取审核状态列表
     */
    List<String> getApprovalStatuses();
    
    /**
     * 系统活动统计
     */
    Map<String, Object> getSystemEventStatistics();
    
    /**
     * 自动更新活动状态
     */
    void updateEventStatuses();
    
    // ==================== Activity模块兼容接口 ====================
    
    /**
     * 获取有积分奖励的活动列表
     */
    List<Event> getActivitiesWithPoints();
    
    /**
     * 根据组织者获取活动列表
     */
    List<Event> getEventsByOrganizer(Long organizerId);
    
    /**
     * 根据状态获取活动列表
     */
    List<Event> getEventsByStatus(String status);
    
    /**
     * 根据类型获取活动列表
     */
    List<Event> getEventsByType(String type);
    
    /**
     * 更新活动状态
     */
    boolean updateEventStatus(Long eventId, String status);
    
    /**
     * 活动签到（重载方法，支持Activity模块的参数格式）
     */
    boolean checkInEvent(Long eventId, Long memberId);
    
    /**
     * 取消报名（重载方法，支持Activity模块的参数格式）
     */
    boolean cancelEnrollment(Long eventId, Long memberId, String reason);
    
    /**
     * 活动评价（Activity模块兼容接口）
     */
    boolean evaluateEvent(Long eventId, Long memberId, Integer rating, String feedback);
    
    /**
     * 发放积分
     */
    boolean awardPoints(Long eventId, Long memberId, Integer points);
    
    /**
     * 获取活动报名列表（重载方法，简化参数）
     */
    List<EventEnrollment> getEventEnrollments(Long eventId);
    
    /**
     * 获取会员报名记录（重载方法，简化参数）
     */
    List<EventEnrollment> getMemberEnrollments(Long memberId);
    
    /**
     * 获取会员统计信息（Activity模块兼容接口）
     */
    Map<String, Object> getMemberStatistics(Long memberId);
}