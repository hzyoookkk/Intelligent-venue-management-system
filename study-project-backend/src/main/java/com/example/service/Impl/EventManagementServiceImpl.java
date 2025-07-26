package com.example.service.Impl;

import com.example.entity.Event;
import com.example.entity.EventEnrollment;
import com.example.entity.EventReview;
import com.example.mapper.EventEnrollmentMapper;
import com.example.mapper.EventMapper;
import com.example.mapper.EventReviewMapper;
import com.example.service.EventManagementService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 活动管理服务实现类
 */
@Service
public class EventManagementServiceImpl implements EventManagementService {
    
    @Resource
    private EventMapper eventMapper;
    
    @Resource
    private EventEnrollmentMapper enrollmentMapper;
    
    @Resource
    private EventReviewMapper reviewMapper;
    
    // ==================== 活动管理 ====================
    
    @Override
    @Transactional
    public Event createEvent(Event event) {
        event.setCreateTime(LocalDateTime.now());
        event.setUpdateTime(LocalDateTime.now());
        event.setCurrentEnrollments(0);
        event.setStatus("draft");
        
        int result = eventMapper.insertEvent(event);
        if (result > 0) {
            return event;
        }
        throw new RuntimeException("创建活动失败");
    }
    
    @Override
    @Transactional
    public Event updateEvent(Event event) {
        Event existingEvent = eventMapper.selectEventById(event.getEventId());
        if (existingEvent == null) {
            throw new RuntimeException("活动不存在");
        }
        
        event.setUpdateTime(LocalDateTime.now());
        int result = eventMapper.updateEvent(event);
        if (result > 0) {
            return eventMapper.selectEventById(event.getEventId());
        }
        throw new RuntimeException("更新活动失败");
    }
    
    @Override
    @Transactional
    public boolean publishEvent(Long eventId) {
        Event event = eventMapper.selectEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (!"draft".equals(event.getStatus())) {
            throw new RuntimeException("只有草稿状态的活动才能发布");
        }
        
        // 检查活动信息是否完整
        if (event.getName() == null || event.getStartTime() == null || event.getEndTime() == null) {
            throw new RuntimeException("活动信息不完整，无法发布");
        }
        
        int result = eventMapper.updateEventStatus(eventId, "published", LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean cancelEvent(Long eventId, String reason) {
        Event event = eventMapper.selectEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 取消所有报名
        List<EventEnrollment> enrollments = enrollmentMapper.selectEnrollmentsByEventId(eventId);
        for (EventEnrollment enrollment : enrollments) {
            if ("enrolled".equals(enrollment.getStatus()) || "checkedIn".equals(enrollment.getStatus())) {
                enrollmentMapper.updateCancellationInfo(enrollment.getEnrollmentId(), 
                    LocalDateTime.now(), reason, LocalDateTime.now());
            }
        }
        
        int result = eventMapper.updateEventStatus(eventId, "cancelled", LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteEvent(Long eventId) {
        Event event = eventMapper.selectEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        // 只有草稿状态的活动才能删除
        if (!"draft".equals(event.getStatus())) {
            throw new RuntimeException("只有草稿状态的活动才能删除");
        }
        
        int result = eventMapper.deleteEvent(eventId);
        return result > 0;
    }
    
    @Override
    public Event getEventById(Long eventId) {
        return eventMapper.selectEventById(eventId);
    }
    
    @Override
    public List<Event> getEventList(String status, String eventType, Long creatorId, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return eventMapper.selectEventsByPage(status, eventType, creatorId, offset, size);
    }
    
    @Override
    public List<Event> searchEvents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return eventMapper.searchEvents(keyword.trim());
    }
    
    @Override
    public List<Event> getUpcomingEvents() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.plusHours(24);
        return eventMapper.selectUpcomingEvents(now, endTime);
    }
    
    @Override
    public List<Event> getOngoingEvents() {
        return eventMapper.selectOngoingEvents(LocalDateTime.now());
    }
    
    @Override
    public List<Event> getPopularEvents(Integer limit) {
        if (limit == null || limit < 1) limit = 10;
        return eventMapper.selectPopularEvents(limit);
    }
    
    @Override
    public Map<String, Object> getEventStatistics(Long eventId) {
        Event event = eventMapper.selectEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("eventInfo", event);
        statistics.put("totalEnrollments", enrollmentMapper.countEnrollmentsByEventId(eventId));
        statistics.put("checkedInCount", enrollmentMapper.countCheckedInByEventId(eventId));
        statistics.put("reviewCount", reviewMapper.countReviewsByEventId(eventId));
        statistics.put("averageRating", reviewMapper.calculateAverageRating(eventId));
        statistics.put("ratingDistribution", reviewMapper.countRatingDistribution(eventId));
        
        return statistics;
    }
    
    // ==================== 活动报名管理 ====================
    
    @Override
    @Transactional
    public EventEnrollment enrollEvent(Long eventId, Long memberId) {
        Event event = eventMapper.selectEventById(eventId);
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (!"published".equals(event.getStatus())) {
            throw new RuntimeException("活动未发布，无法报名");
        }
        
        if (event.getRegistrationDeadline() != null && LocalDateTime.now().isAfter(event.getRegistrationDeadline())) {
            throw new RuntimeException("报名已截止");
        }
        
        if (enrollmentMapper.isEnrolled(eventId, memberId)) {
            throw new RuntimeException("您已报名该活动");
        }
        
        if (event.getCurrentEnrollments() >= event.getCapacity()) {
            throw new RuntimeException("活动已满员");
        }
        
        EventEnrollment enrollment = new EventEnrollment(eventId, memberId, event.getRequiresApproval());
        int result = enrollmentMapper.insertEnrollment(enrollment);
        
        if (result > 0) {
            // 更新活动报名人数
            eventMapper.updateEventEnrollmentCount(eventId, event.getCurrentEnrollments() + 1, LocalDateTime.now());
            return enrollment;
        }
        
        throw new RuntimeException("报名失败");
    }
    
    @Override
    @Transactional
    public boolean cancelEnrollment(Long enrollmentId, String reason) {
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if ("cancelled".equals(enrollment.getStatus())) {
            throw new RuntimeException("报名已取消");
        }
        
        int result = enrollmentMapper.updateCancellationInfo(enrollmentId, LocalDateTime.now(), reason, LocalDateTime.now());
        
        if (result > 0) {
            // 更新活动报名人数
            Event event = eventMapper.selectEventById(enrollment.getEventId());
            if (event != null && event.getCurrentEnrollments() > 0) {
                eventMapper.updateEventEnrollmentCount(enrollment.getEventId(), 
                    event.getCurrentEnrollments() - 1, LocalDateTime.now());
            }
            return true;
        }
        
        return false;
    }
    
    @Override
    @Transactional
    public boolean checkInEvent(Long enrollmentId) {
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"enrolled".equals(enrollment.getStatus())) {
            throw new RuntimeException("当前状态无法签到");
        }
        
        if (!"approved".equals(enrollment.getApprovalStatus())) {
            throw new RuntimeException("报名未通过审核，无法签到");
        }
        
        Event event = eventMapper.selectEventById(enrollment.getEventId());
        if (event == null) {
            throw new RuntimeException("活动不存在");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(event.getStartTime().minusMinutes(30))) {
            throw new RuntimeException("活动开始前30分钟才能签到");
        }
        
        if (now.isAfter(event.getEndTime())) {
            throw new RuntimeException("活动已结束，无法签到");
        }
        
        int result = enrollmentMapper.updateCheckInInfo(enrollmentId, now, now);
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean completeEvent(Long enrollmentId) {
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"checkedIn".equals(enrollment.getStatus())) {
            throw new RuntimeException("必须先签到才能完成活动");
        }
        
        int result = enrollmentMapper.updateCompletionInfo(enrollmentId, LocalDateTime.now(), LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean approveEnrollment(Long enrollmentId, boolean approved, String remarks) {
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"pending".equals(enrollment.getApprovalStatus())) {
            throw new RuntimeException("报名已审核");
        }
        
        String approvalStatus = approved ? "approved" : "rejected";
        int result = enrollmentMapper.updateApprovalInfo(enrollmentId, approvalStatus, 
            LocalDateTime.now(), remarks, LocalDateTime.now());
        
        return result > 0;
    }
    
    @Override
    public List<EventEnrollment> getEventEnrollments(Long eventId, String status, String approvalStatus, 
                                                    Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return enrollmentMapper.selectEnrollmentsByPage(eventId, null, status, approvalStatus, offset, size);
    }
    
    @Override
    public List<EventEnrollment> getMemberEnrollments(Long memberId, String status, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return enrollmentMapper.selectEnrollmentsByPage(null, memberId, status, null, offset, size);
    }
    
    @Override
    public List<EventEnrollment> getAllEnrollments(String status, String approvalStatus, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return enrollmentMapper.selectEnrollmentsByPage(null, null, status, approvalStatus, offset, size);
    }
    
    @Override
    public boolean isEnrolled(Long eventId, Long memberId) {
        return enrollmentMapper.isEnrolled(eventId, memberId);
    }
    
    @Override
    public Map<String, Object> getEnrollmentStatistics(Long eventId) {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalEnrollments", enrollmentMapper.countEnrollmentsByEventId(eventId));
        statistics.put("checkedInCount", enrollmentMapper.countCheckedInByEventId(eventId));
        
        return statistics;
    }
    
    @Override
    public Map<String, Object> getEnrollmentStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalEnrollments", enrollmentMapper.countAllEnrollments());
        statistics.put("pendingApproval", enrollmentMapper.countEnrollmentsByApprovalStatus("pending"));
        statistics.put("approvedEnrollments", enrollmentMapper.countEnrollmentsByApprovalStatus("approved"));
        statistics.put("rejectedEnrollments", enrollmentMapper.countEnrollmentsByApprovalStatus("rejected"));
        statistics.put("checkedInCount", enrollmentMapper.countEnrollmentsByStatus("checkedIn"));
        statistics.put("completedCount", enrollmentMapper.countEnrollmentsByStatus("completed"));
        
        return statistics;
    }
    
    @Override
    public Map<String, Object> getMemberEventStatistics(Long memberId) {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalEnrollments", enrollmentMapper.countEnrollmentsByMemberId(memberId));
        statistics.put("completedEvents", enrollmentMapper.countCompletedByMemberId(memberId));
        statistics.put("totalReviews", reviewMapper.countReviewsByMemberId(memberId));
        
        return statistics;
    }
    
    // ==================== 活动评价管理 ====================
    
    @Override
    @Transactional
    public EventReview createEventReview(Long enrollmentId, Integer rating, String reviewContent, Boolean isAnonymous) {
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"completed".equals(enrollment.getStatus())) {
            throw new RuntimeException("只有完成的活动才能评价");
        }
        
        if (reviewMapper.hasReviewed(enrollmentId)) {
            throw new RuntimeException("您已评价过该活动");
        }
        
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("评分必须在1-5分之间");
        }
        
        EventReview review = new EventReview(enrollmentId, enrollment.getEventId(), 
            enrollment.getMemberId(), rating, reviewContent, isAnonymous);
        
        int result = reviewMapper.insertReview(review);
        if (result > 0) {
            return review;
        }
        
        throw new RuntimeException("评价失败");
    }
    
    @Override
    @Transactional
    public EventReview updateEventReview(Long reviewId, Integer rating, String reviewContent) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("评分必须在1-5分之间");
        }
        
        int result = reviewMapper.updateReview(reviewId, rating, reviewContent, LocalDateTime.now());
        if (result > 0) {
            return reviewMapper.selectReviewById(reviewId);
        }
        
        throw new RuntimeException("更新评价失败");
    }
    
    @Override
    @Transactional
    public boolean deleteEventReview(Long reviewId) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int result = reviewMapper.deleteReview(reviewId);
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean replyToReview(Long reviewId, String adminReply) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int result = reviewMapper.updateAdminReply(reviewId, adminReply, LocalDateTime.now(), LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean likeReview(Long reviewId) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int newLikeCount = review.getLikeCount() + 1;
        int result = reviewMapper.updateLikeCount(reviewId, newLikeCount, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean unlikeReview(Long reviewId) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int newLikeCount = Math.max(0, review.getLikeCount() - 1);
        int result = reviewMapper.updateLikeCount(reviewId, newLikeCount, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean toggleReviewVisibility(Long reviewId, String status) {
        EventReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int result = reviewMapper.updateReviewStatus(reviewId, status, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    public List<EventReview> getEventReviews(Long eventId, Integer rating, String sortBy, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        if ("popular".equals(sortBy)) {
            return reviewMapper.selectPopularReviews(eventId, size);
        } else if ("latest".equals(sortBy)) {
            return reviewMapper.selectLatestReviews(eventId, size);
        } else {
            int offset = (page - 1) * size;
            return reviewMapper.selectReviewsByPage(eventId, null, "published", rating, offset, size);
        }
    }
    
    @Override
    public List<EventReview> getMemberReviews(Long memberId, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return reviewMapper.selectReviewsByPage(null, memberId, null, null, offset, size);
    }
    
    @Override
    public boolean hasReviewed(Long enrollmentId) {
        return reviewMapper.hasReviewed(enrollmentId);
    }
    
    @Override
    public Map<String, Object> getReviewStatistics(Long eventId) {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalReviews", reviewMapper.countReviewsByEventId(eventId));
        statistics.put("averageRating", reviewMapper.calculateAverageRating(eventId));
        statistics.put("ratingDistribution", reviewMapper.countRatingDistribution(eventId));
        
        return statistics;
    }
    
    // ==================== 系统管理 ====================
    
    @Override
    public List<String> getEventTypes() {
        return Arrays.asList("competition", "training", "lecture", "social");
    }
    
    @Override
    public List<String> getEventStatuses() {
        return Arrays.asList("draft", "published", "ongoing", "completed", "cancelled");
    }
    
    @Override
    public List<String> getEnrollmentStatuses() {
        return Arrays.asList("enrolled", "checkedIn", "completed", "cancelled");
    }
    
    @Override
    public List<String> getApprovalStatuses() {
        return Arrays.asList("pending", "approved", "rejected");
    }
    
    @Override
    public Map<String, Object> getSystemEventStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalEvents", eventMapper.countEvents(null, null, null));
        statistics.put("publishedEvents", eventMapper.countEvents("published", null, null));
        statistics.put("ongoingEvents", eventMapper.countEvents("ongoing", null, null));
        statistics.put("completedEvents", eventMapper.countEvents("completed", null, null));
        
        return statistics;
    }
    
    @Override
    @Transactional
    public void updateEventStatuses() {
        LocalDateTime now = LocalDateTime.now();
        
        // 更新已发布的活动为进行中
        List<Event> publishedEvents = eventMapper.selectEventsByStatus("published");
        for (Event event : publishedEvents) {
            if (now.isAfter(event.getStartTime()) && now.isBefore(event.getEndTime())) {
                eventMapper.updateEventStatus(event.getEventId(), "ongoing", now);
            }
        }
        
        // 更新进行中的活动为已完成
        List<Event> ongoingEvents = eventMapper.selectEventsByStatus("ongoing");
        for (Event event : ongoingEvents) {
            if (now.isAfter(event.getEndTime())) {
                eventMapper.updateEventStatus(event.getEventId(), "completed", now);
                
                // 自动完成所有已签到的报名
                List<EventEnrollment> checkedInEnrollments = enrollmentMapper.selectEnrollmentsByEventId(event.getEventId());
                for (EventEnrollment enrollment : checkedInEnrollments) {
                    if ("checkedIn".equals(enrollment.getStatus())) {
                        enrollmentMapper.updateCompletionInfo(enrollment.getEnrollmentId(), now, now);
                    }
                }
            }
        }
    }

    
    @Override
    public List<Event> getActivitiesWithPoints() {
        return eventMapper.selectActivitiesWithPoints();
    }
    
    @Override
    public List<Event> getEventsByOrganizer(Long organizerId) {
        return eventMapper.selectEventsByOrganizer(organizerId);
    }
    
    @Override
    public List<Event> getEventsByStatus(String status) {
        return eventMapper.selectEventsByStatus(status);
    }
    
    @Override
    public List<Event> getEventsByType(String type) {
        return eventMapper.selectEventsByType(type);
    }
    
    @Override
    @Transactional
    public boolean updateEventStatus(Long eventId, String status) {
        int result = eventMapper.updateEventStatus(eventId, status, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean checkInEvent(Long eventId, Long memberId) {
        // 根据eventId和memberId查找报名记录
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentByActivityAndMember(eventId, memberId);
        if (enrollment == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        if (!"enrolled".equals(enrollment.getStatus())) {
            throw new RuntimeException("报名状态不正确，无法签到");
        }
        
        // 更新签到时间
        int result = enrollmentMapper.updateAttendanceTime(enrollment.getEnrollmentId(), LocalDateTime.now(), LocalDateTime.now());
        if (result > 0) {
            // 更新状态为已签到
            enrollmentMapper.updateEnrollmentStatus(enrollment.getEnrollmentId(), "checkedIn", LocalDateTime.now());
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean cancelEnrollment(Long eventId, Long memberId, String reason) {
        // 根据eventId和memberId查找报名记录
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentByActivityAndMember(eventId, memberId);
        if (enrollment == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        if ("cancelled".equals(enrollment.getStatus())) {
            throw new RuntimeException("报名已取消");
        }
        
        int result = enrollmentMapper.updateCancellationInfo(enrollment.getEnrollmentId(), 
            LocalDateTime.now(), reason, LocalDateTime.now());
        if (result > 0) {
            // 更新活动当前报名人数
            Event event = eventMapper.selectEventById(eventId);
            if (event != null && event.getCurrentEnrollments() > 0) {
                eventMapper.updateCurrentEnrollments(eventId, event.getCurrentEnrollments() - 1, LocalDateTime.now());
            }
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean evaluateEvent(Long eventId, Long memberId, Integer rating, String feedback) {
        // 根据eventId和memberId查找报名记录
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentByActivityAndMember(eventId, memberId);
        if (enrollment == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        if (!"checkedIn".equals(enrollment.getStatus()) && !"completed".equals(enrollment.getStatus())) {
            throw new RuntimeException("只有已签到或已完成的活动才能评价");
        }
        
        // 更新评分和反馈
        int result = enrollmentMapper.updateRatingAndFeedback(enrollment.getEnrollmentId(), rating, feedback, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean awardPoints(Long eventId, Long memberId, Integer points) {
        // 根据eventId和memberId查找报名记录
        EventEnrollment enrollment = enrollmentMapper.selectEnrollmentByActivityAndMember(eventId, memberId);
        if (enrollment == null) {
            throw new RuntimeException("未找到报名记录");
        }
        
        // 更新获得积分
        int result = enrollmentMapper.updatePointsEarned(enrollment.getEnrollmentId(), points, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    public List<EventEnrollment> getEventEnrollments(Long eventId) {
        return enrollmentMapper.selectEnrollmentsByEventId(eventId);
    }
    
    @Override
    public List<EventEnrollment> getMemberEnrollments(Long memberId) {
        return enrollmentMapper.selectEnrollmentsByMemberId(memberId);
    }
    
    @Override
    public Map<String, Object> getMemberStatistics(Long memberId) {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取会员参与的活动总数
        List<EventEnrollment> enrollments = enrollmentMapper.selectEnrollmentsByMemberId(memberId);
        statistics.put("totalActivities", enrollments.size());
        
        // 统计各种状态的活动数量
        long enrolledCount = enrollments.stream().filter(e -> "enrolled".equals(e.getStatus())).count();
        long checkedInCount = enrollments.stream().filter(e -> "checkedIn".equals(e.getStatus())).count();
        long completedCount = enrollments.stream().filter(e -> "completed".equals(e.getStatus())).count();
        long cancelledCount = enrollments.stream().filter(e -> "cancelled".equals(e.getStatus())).count();
        
        statistics.put("enrolledActivities", enrolledCount);
        statistics.put("checkedInActivities", checkedInCount);
        statistics.put("completedActivities", completedCount);
        statistics.put("cancelledActivities", cancelledCount);
        
        // 计算总积分
        Integer totalPoints = enrollmentMapper.sumPointsByMemberId(memberId);
        statistics.put("totalPoints", totalPoints != null ? totalPoints : 0);
        
        // 计算平均评分
        double averageRating = enrollments.stream()
            .filter(e -> e.getRating() != null)
            .mapToInt(EventEnrollment::getRating)
            .average()
            .orElse(0.0);
        statistics.put("averageRating", averageRating);
        
        return statistics;
    }
}