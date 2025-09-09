package com.example.service.Impl;

import com.example.entity.Course;
import com.example.entity.Schedule;
import com.example.entity.CourseEnrollment;
import com.example.entity.CourseReview;
import com.example.mapper.CourseMapper;
import com.example.mapper.ScheduleMapper;
import com.example.mapper.CourseEnrollmentMapper;
import com.example.mapper.CourseReviewMapper;
import com.example.service.CourseService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 课程管理服务实现类
 */
@Service
public class CourseServiceImpl implements CourseService {
    
    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);
    
    @Resource
    private CourseMapper courseMapper;
    
    @Resource
    private ScheduleMapper scheduleMapper;
    
    @Resource
    private CourseEnrollmentMapper enrollmentMapper;
    
    @Resource
    private CourseReviewMapper reviewMapper;
    
    // ==================== 课程管理 ====================
    
    @Override
    @Transactional
    public Course createCourse(Course course) {
        course.setCreateTime(LocalDateTime.now());
        course.setUpdateTime(LocalDateTime.now());
        course.setStatus("draft"); // 默认为草稿状态
        
        int result = courseMapper.insertCourse(course);
        if (result > 0) {
            return course;
        }
        throw new RuntimeException("创建课程失败");
    }
    
    @Override
    @Transactional
    public Course updateCourse(Course course) {
        Course existingCourse = courseMapper.selectCourseById(course.getCourseId());
        if (existingCourse == null) {
            throw new RuntimeException("课程不存在");
        }
        
        course.setUpdateTime(LocalDateTime.now());
        int result = courseMapper.updateCourse(course);
        if (result > 0) {
            return courseMapper.selectCourseById(course.getCourseId());
        }
        throw new RuntimeException("更新课程失败");
    }
    
    @Override
    @Transactional
    public boolean activateCourse(Long courseId) {
        Course course = courseMapper.selectCourseById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        if ("active".equals(course.getStatus())) {
            throw new RuntimeException("课程已经是激活状态");
        }
        
        // 检查课程信息是否完整
        if (course.getName() == null || course.getCoachId() == null || course.getPrice() == null) {
            throw new RuntimeException("课程信息不完整，无法激活");
        }
        
        int result = courseMapper.updateCourseStatus(courseId, "active", LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deactivateCourse(Long courseId, String reason) {
        Course course = courseMapper.selectCourseById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        // 取消所有未来的排课
        List<Schedule> schedules = scheduleMapper.selectSchedulesByCourse(courseId);
        for (Schedule schedule : schedules) {
            if ("scheduled".equals(schedule.getStatus()) && 
                schedule.getScheduleDate().isAfter(LocalDate.now())) {
                scheduleMapper.cancelSchedule(schedule.getScheduleId(), reason, LocalDateTime.now());
                
                // 取消该排课的所有报名
                List<CourseEnrollment> enrollments = enrollmentMapper.selectEnrollmentsBySchedule(schedule.getScheduleId());
                for (CourseEnrollment enrollment : enrollments) {
                    if ("enrolled".equals(enrollment.getEnrollmentStatus())) {
                        enrollmentMapper.cancelEnrollment(enrollment.getEnrollmentId(), 
                            LocalDateTime.now(), reason, LocalDateTime.now());
                    }
                }
            }
        }
        
        int result = courseMapper.updateCourseStatus(courseId, "inactive", LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteCourse(Long courseId) {
        Course course = courseMapper.selectCourseById(courseId);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        
        // 检查是否有关联的排课
        List<Schedule> schedules = scheduleMapper.selectSchedulesByCourse(courseId);
        if (!schedules.isEmpty()) {
            throw new RuntimeException("课程存在关联的排课，无法删除");
        }
        
        int result = courseMapper.deleteCourse(courseId);
        return result > 0;
    }
    
    @Override
    public Course getCourseById(Long courseId) {
        return courseMapper.selectCourseById(courseId);
    }
    
    @Override
    public Map<String, Object> getCourseList(String status, String courseType, String difficultyLevel, 
                                            Long creatorId, Integer page, Integer size) {
        log.debug("getCourseList called with params: status={}, courseType={}, difficultyLevel={}, creatorId={}, page={}, size={}", 
                 status, courseType, difficultyLevel, creatorId, page, size);
        
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        log.debug("Query parameters: offset={}, size={}", offset, size);
        
        try {
            List<Course> courses = courseMapper.selectCoursesByPage(status, courseType, difficultyLevel, 
                                                                   creatorId, offset, size);
            log.debug("Found {} courses", courses != null ? courses.size() : 0);
            
            int total = courseMapper.countCourses(status, courseType, difficultyLevel, creatorId);
            log.debug("Total course count: {}", total);
            
            Map<String, Object> result = new HashMap<>();
            result.put("courses", courses);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (int) Math.ceil((double) total / size));
            
            log.debug("getCourseList result: {}", result);
            return result;
        } catch (Exception e) {
            log.error("Error in getCourseList: ", e);
            throw new RuntimeException("获取课程列表失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return courseMapper.searchCourses(keyword.trim());
    }
    
    @Override
    public List<Course> getPopularCourses(Integer limit) {
        if (limit == null || limit < 1) limit = 10;
        return courseMapper.selectPopularCourses(limit);
    }
    
    @Override
    public List<Course> getCoursesByCoach(Long coachId) {
        return courseMapper.selectCoursesByCoach(coachId);
    }
    
    // ==================== 排课管理 ====================
    
    @Override
    @Transactional
    public Schedule createSchedule(Schedule schedule) {
        // 检查课程是否存在且激活
        Course course = courseMapper.selectCourseById(schedule.getCourseId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        if (!"active".equals(course.getStatus())) {
            throw new RuntimeException("只能为激活状态的课程创建排课");
        }
        
        // 检查时间冲突
        boolean hasConflict = checkTimeConflict(schedule.getScheduleDate(), schedule.getLocation(), 
                                               schedule.getStartTime().toString(), schedule.getEndTime().toString());
        if (hasConflict) {
            throw new RuntimeException("该时间段和地点已有其他排课，存在冲突");
        }
        
        schedule.setCreateTime(LocalDateTime.now());
        schedule.setUpdateTime(LocalDateTime.now());
        schedule.setCurrentEnrollments(0);
        schedule.setStatus("scheduled");
        
        int result = scheduleMapper.insertSchedule(schedule);
        if (result > 0) {
            return schedule;
        }
        throw new RuntimeException("创建排课失败");
    }
    
    @Override
    @Transactional
    public Schedule updateSchedule(Schedule schedule) {
        Schedule existingSchedule = scheduleMapper.selectScheduleById(schedule.getScheduleId());
        if (existingSchedule == null) {
            throw new RuntimeException("排课不存在");
        }
        
        // 如果修改了时间或地点，需要检查冲突
        if (!existingSchedule.getScheduleDate().equals(schedule.getScheduleDate()) ||
            !existingSchedule.getLocation().equals(schedule.getLocation()) ||
            !existingSchedule.getStartTime().equals(schedule.getStartTime()) ||
            !existingSchedule.getEndTime().equals(schedule.getEndTime())) {
            
            boolean hasConflict = checkTimeConflict(schedule.getScheduleDate(), schedule.getLocation(), 
                                                   schedule.getStartTime().toString(), schedule.getEndTime().toString());
            if (hasConflict) {
                throw new RuntimeException("该时间段和地点已有其他排课，存在冲突");
            }
        }
        
        schedule.setUpdateTime(LocalDateTime.now());
        int result = scheduleMapper.updateSchedule(schedule);
        if (result > 0) {
            return scheduleMapper.selectScheduleById(schedule.getScheduleId());
        }
        throw new RuntimeException("更新排课失败");
    }
    
    @Override
    @Transactional
    public boolean cancelSchedule(Long scheduleId, String reason) {
        Schedule schedule = scheduleMapper.selectScheduleById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排课不存在");
        }
        
        // 取消所有报名
        List<CourseEnrollment> enrollments = enrollmentMapper.selectEnrollmentsBySchedule(scheduleId);
        for (CourseEnrollment enrollment : enrollments) {
            if ("enrolled".equals(enrollment.getEnrollmentStatus()) || "checkedIn".equals(enrollment.getEnrollmentStatus())) {
                enrollmentMapper.cancelEnrollment(enrollment.getEnrollmentId(), 
                    LocalDateTime.now(), reason, LocalDateTime.now());
            }
        }
        
        int result = scheduleMapper.cancelSchedule(scheduleId, reason, LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteSchedule(Long scheduleId) {
        Schedule schedule = scheduleMapper.selectScheduleById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排课不存在");
        }
        
        // 检查是否有报名记录
        List<CourseEnrollment> enrollments = enrollmentMapper.selectEnrollmentsBySchedule(scheduleId);
        if (!enrollments.isEmpty()) {
            throw new RuntimeException("排课存在报名记录，无法删除");
        }
        
        int result = scheduleMapper.deleteSchedule(scheduleId);
        return result > 0;
    }
    
    @Override
    public Schedule getScheduleById(Long scheduleId) {
        return scheduleMapper.selectScheduleById(scheduleId);
    }
    
    @Override
    public Map<String, Object> getScheduleList(String status, Long courseId, LocalDate date, 
                                              Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        
        List<Schedule> schedules = scheduleMapper.selectSchedulesByPage(status, courseId, date, offset, size);
        int total = scheduleMapper.countSchedules(status, courseId, date);
        
        Map<String, Object> result = new HashMap<>();
        result.put("schedules", schedules);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        
        return result;
    }
    
    @Override
    public List<Schedule> getSchedulesByCourse(Long courseId) {
        return scheduleMapper.selectSchedulesByCourse(courseId);
    }
    
    @Override
    public List<Schedule> getSchedulesByDate(LocalDate date) {
        return scheduleMapper.selectSchedulesByDate(date);
    }
    
    @Override
    public List<Schedule> getSchedulesByDateRange(LocalDate startDate, LocalDate endDate) {
        return scheduleMapper.selectSchedulesByDateRange(startDate, endDate);
    }
    
    @Override
    public List<Schedule> getUpcomingSchedules(Integer limit) {
        if (limit == null || limit < 1) limit = 10;
        LocalDate today = LocalDate.now();
        String currentTime = LocalTime.now().toString();
        return scheduleMapper.selectUpcomingSchedules(today, currentTime, limit);
    }
    
    @Override
    public boolean checkTimeConflict(LocalDate date, String location, String startTime, String endTime) {
        int count = scheduleMapper.checkTimeConflict(date, location, startTime, endTime);
        return count > 0;
    }
    
    // ==================== 报名管理 ====================
    
    @Override
    @Transactional
    public CourseEnrollment enrollCourse(Long scheduleId, Long memberId) {
        // 检查排课是否存在
        Schedule schedule = scheduleMapper.selectScheduleById(scheduleId);
        if (schedule == null) {
            throw new RuntimeException("排课不存在");
        }
        
        if (!"scheduled".equals(schedule.getStatus())) {
            throw new RuntimeException("该排课不可报名");
        }
        
        // 检查是否已报名
        int existingCount = enrollmentMapper.checkEnrollmentExists(scheduleId, memberId);
        if (existingCount > 0) {
            throw new RuntimeException("您已报名该课程");
        }
        
        // 检查容量
        if (schedule.getCurrentEnrollments() >= schedule.getCapacity()) {
            throw new RuntimeException("课程已满员");
        }
        
        // 创建报名记录
        CourseEnrollment enrollment = new CourseEnrollment(scheduleId, memberId, 
            "会员" + memberId, schedule.getCourseName(), schedule.getInstructorName());
        
        int result = enrollmentMapper.insertEnrollment(enrollment);
        if (result > 0) {
            // 更新排课报名人数
            int newCount = schedule.getCurrentEnrollments() + 1;
            scheduleMapper.updateScheduleEnrollmentCount(scheduleId, newCount, LocalDateTime.now());
            return enrollment;
        }
        throw new RuntimeException("报名失败");
    }
    
    @Override
    @Transactional
    public boolean cancelEnrollment(Long enrollmentId, String reason) {
        CourseEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"enrolled".equals(enrollment.getEnrollmentStatus())) {
            throw new RuntimeException("该报名无法取消");
        }
        
        int result = enrollmentMapper.cancelEnrollment(enrollmentId, LocalDateTime.now(), reason, LocalDateTime.now());
        if (result > 0) {
            // 更新排课报名人数
            Schedule schedule = scheduleMapper.selectScheduleById(enrollment.getScheduleId());
            if (schedule != null) {
                int newCount = Math.max(0, schedule.getCurrentEnrollments() - 1);
                scheduleMapper.updateScheduleEnrollmentCount(enrollment.getScheduleId(), newCount, LocalDateTime.now());
            }
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean checkInCourse(Long enrollmentId) {
        CourseEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"enrolled".equals(enrollment.getEnrollmentStatus())) {
            throw new RuntimeException("该报名无法签到");
        }
        
        int result = enrollmentMapper.checkIn(enrollmentId, LocalDateTime.now(), LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean completeCourse(Long enrollmentId) {
        CourseEnrollment enrollment = enrollmentMapper.selectEnrollmentById(enrollmentId);
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        
        if (!"checkedIn".equals(enrollment.getEnrollmentStatus())) {
            throw new RuntimeException("需要先签到才能完成课程");
        }
        
        int result = enrollmentMapper.completeCourse(enrollmentId, LocalDateTime.now(), LocalDateTime.now());
        return result > 0;
    }
    
    @Override
    public CourseEnrollment getEnrollmentById(Long enrollmentId) {
        return enrollmentMapper.selectEnrollmentById(enrollmentId);
    }
    
    @Override
    public Map<String, Object> getEnrollmentList(String status, Long memberId, Long scheduleId, 
                                                Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        
        List<CourseEnrollment> enrollments = enrollmentMapper.selectEnrollmentsByPage(status, memberId, 
                                                                                     scheduleId, offset, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("enrollments", enrollments);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    @Override
    public List<CourseEnrollment> getEnrollmentsByMember(Long memberId) {
        return enrollmentMapper.selectEnrollmentsByMember(memberId);
    }
    
    @Override
    public List<CourseEnrollment> getEnrollmentsBySchedule(Long scheduleId) {
        return enrollmentMapper.selectEnrollmentsBySchedule(scheduleId);
    }
    
    @Override
    public List<CourseEnrollment> getUpcomingEnrollmentsByMember(Long memberId) {
        return enrollmentMapper.selectUpcomingEnrollmentsByMember(memberId);
    }
    
    @Override
    public List<CourseEnrollment> getHistoryEnrollmentsByMember(Long memberId) {
        return enrollmentMapper.selectHistoryEnrollmentsByMember(memberId);
    }
    
    // ==================== 评价管理 ====================
    
    @Override
    @Transactional
    public CourseReview createReview(CourseReview review) {
        // 检查是否已评价
        int existingCount = reviewMapper.checkReviewExists(review.getEnrollmentId());
        if (existingCount > 0) {
            throw new RuntimeException("您已评价过该课程");
        }
        
        // 检查报名记录是否存在且已完成
        CourseEnrollment enrollment = enrollmentMapper.selectEnrollmentById(review.getEnrollmentId());
        if (enrollment == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (!"completed".equals(enrollment.getEnrollmentStatus())) {
            throw new RuntimeException("只能评价已完成的课程");
        }
        
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        review.setStatus("approved"); // 默认通过
        
        int result = reviewMapper.insertReview(review);
        if (result > 0) {
            return review;
        }
        throw new RuntimeException("创建评价失败");
    }
    
    @Override
    @Transactional
    public CourseReview updateReview(CourseReview review) {
        CourseReview existingReview = reviewMapper.selectReviewById(review.getReviewId());
        if (existingReview == null) {
            throw new RuntimeException("评价不存在");
        }
        
        review.setUpdateTime(LocalDateTime.now());
        int result = reviewMapper.updateReview(review);
        if (result > 0) {
            return reviewMapper.selectReviewById(review.getReviewId());
        }
        throw new RuntimeException("更新评价失败");
    }
    
    @Override
    @Transactional
    public boolean deleteReview(Long reviewId) {
        CourseReview review = reviewMapper.selectReviewById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        
        int result = reviewMapper.deleteReview(reviewId);
        return result > 0;
    }
    
    @Override
    public CourseReview getReviewById(Long reviewId) {
        return reviewMapper.selectReviewById(reviewId);
    }
    
    @Override
    public Map<String, Object> getReviewList(String status, Long courseId, Long memberId, 
                                            Integer rating, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        int offset = (page - 1) * size;
        
        List<CourseReview> reviews = reviewMapper.selectReviewsByPage(status, courseId, memberId, 
                                                                     rating, offset, size);
        
        Map<String, Object> result = new HashMap<>();
        result.put("reviews", reviews);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
    
    @Override
    public List<CourseReview> getReviewsByCourse(Long courseId) {
        return reviewMapper.selectReviewsByCourse(courseId);
    }
    
    @Override
    public List<CourseReview> getReviewsByMember(Long memberId) {
        return reviewMapper.selectReviewsByMember(memberId);
    }
    
    @Override
    public Double getCourseAverageRating(Long courseId) {
        return reviewMapper.calculateAverageRating(courseId);
    }
    
    @Override
    public Map<Integer, Integer> getCourseRatingDistribution(Long courseId) {
        List<Object> distribution = reviewMapper.countRatingDistribution(courseId);
        Map<Integer, Integer> result = new HashMap<>();
        
        // 初始化所有评分等级
        for (int i = 1; i <= 5; i++) {
            result.put(i, 0);
        }
        
        // 填充实际数据
        for (Object item : distribution) {
            if (item instanceof Map) {
                Map<String, Object> map = (Map<String, Object>) item;
                Integer rating = (Integer) map.get("rating");
                Integer count = (Integer) map.get("count");
                if (rating != null && count != null) {
                    result.put(rating, count);
                }
            }
        }
        
        return result;
    }
    
    @Override
    public List<CourseReview> getLatestReviews(Integer limit) {
        if (limit == null || limit < 1) limit = 10;
        return reviewMapper.selectLatestReviews(limit);
    }
    
    @Override
    public List<CourseReview> getHighRatingReviews(Integer minRating, Integer limit) {
        if (minRating == null || minRating < 1) minRating = 4;
        if (limit == null || limit < 1) limit = 10;
        return reviewMapper.selectHighRatingReviews(minRating, limit);
    }
    
    @Override
    public Map<String, Object> getMyEnrollments(Long memberId, String enrollmentStatus, 
                                               String courseType, String timeRange, 
                                               Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 构建查询参数
        Map<String, Object> params = new HashMap<>();
        params.put("memberId", memberId);
        params.put("enrollmentStatus", enrollmentStatus);
        params.put("courseType", courseType);
        params.put("timeRange", timeRange);
        params.put("offset", offset);
        params.put("size", size);
        
        // 查询报名列表
        List<CourseEnrollment> enrollments = enrollmentMapper.selectMyEnrollments(params);
        
        // 查询总数
        int total = enrollmentMapper.countMyEnrollments(params);
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("enrollments", enrollments);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        result.put("totalPages", (int) Math.ceil((double) total / size));
        
        return result;
    }
}