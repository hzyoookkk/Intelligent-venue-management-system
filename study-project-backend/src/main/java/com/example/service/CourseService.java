package com.example.service;

import com.example.entity.Course;
import com.example.entity.Schedule;
import com.example.entity.CourseEnrollment;
import com.example.entity.CourseReview;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 课程管理服务接口
 */
public interface CourseService {
    
    // ==================== 课程管理 ====================
    
    /**
     * 创建课程
     */
    Course createCourse(Course course);
    
    /**
     * 更新课程信息
     */
    Course updateCourse(Course course);
    
    /**
     * 激活课程
     */
    boolean activateCourse(Long courseId);
    
    /**
     * 停用课程
     */
    boolean deactivateCourse(Long courseId, String reason);
    
    /**
     * 删除课程
     */
    boolean deleteCourse(Long courseId);
    
    /**
     * 根据ID获取课程详情
     */
    Course getCourseById(Long courseId);
    
    /**
     * 获取所有课程
     */

    
    /**
     * 获取课程列表
     */
    Map<String, Object> getCourseList(String status, String courseType, String difficulty, 
                                     Long creatorId, Integer page, Integer size);
    
    /**
     * 搜索课程
     */
    List<Course> searchCourses(String keyword);
    
    /**
     * 获取热门课程
     */
    List<Course> getPopularCourses(Integer limit);
    
    /**
     * 根据教练获取课程
     */
    List<Course> getCoursesByCoach(Long coachId);
    
    // ==================== 排课管理 ====================
    
    /**
     * 创建排课
     */
    Schedule createSchedule(Schedule schedule);
    
    /**
     * 更新排课信息
     */
    Schedule updateSchedule(Schedule schedule);
    
    /**
     * 取消排课
     */
    boolean cancelSchedule(Long scheduleId, String reason);
    
    /**
     * 删除排课
     */
    boolean deleteSchedule(Long scheduleId);
    
    /**
     * 根据ID获取排课详情
     */
    Schedule getScheduleById(Long scheduleId);
    
    /**
     * 获取排课列表
     */
    Map<String, Object> getScheduleList(String status, Long courseId, LocalDate date, 
                                       Integer page, Integer size);
    
    /**
     * 根据课程获取排课
     */
    List<Schedule> getSchedulesByCourse(Long courseId);
    
    /**
     * 根据日期获取排课
     */
    List<Schedule> getSchedulesByDate(LocalDate date);
    
    /**
     * 获取日期范围内的排课
     */
    List<Schedule> getSchedulesByDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * 获取即将开始的排课
     */
    List<Schedule> getUpcomingSchedules(Integer limit);
    
    /**
     * 检查时间冲突
     */
    boolean checkTimeConflict(LocalDate date, String location, String startTime, String endTime);
    
    // ==================== 报名管理 ====================
    
    /**
     * 课程报名
     */
    CourseEnrollment enrollCourse(Long scheduleId, Long memberId);
    
    /**
     * 取消报名
     */
    boolean cancelEnrollment(Long enrollmentId, String reason);
    
    /**
     * 课程签到
     */
    boolean checkInCourse(Long enrollmentId);
    
    /**
     * 完成课程
     */
    boolean completeCourse(Long enrollmentId);
    
    /**
     * 获取报名详情
     */
    CourseEnrollment getEnrollmentById(Long enrollmentId);
    
    /**
     * 获取报名列表
     */
    Map<String, Object> getEnrollmentList(String status, Long memberId, Long scheduleId, 
                                         Integer page, Integer size);
    
    /**
     * 根据会员获取报名记录
     */
    List<CourseEnrollment> getEnrollmentsByMember(Long memberId);
    
    /**
     * 根据排课获取报名记录
     */
    List<CourseEnrollment> getEnrollmentsBySchedule(Long scheduleId);
    
    /**
     * 获取会员即将上课的报名
     */
    List<CourseEnrollment> getUpcomingEnrollmentsByMember(Long memberId);
    
    /**
     * 获取会员历史课程记录
     */
    List<CourseEnrollment> getHistoryEnrollmentsByMember(Long memberId);
    
    // ==================== 评价管理 ====================
    
    /**
     * 创建课程评价
     */
    CourseReview createReview(CourseReview review);
    
    /**
     * 更新评价
     */
    CourseReview updateReview(CourseReview review);
    
    /**
     * 删除评价
     */
    boolean deleteReview(Long reviewId);
    
    /**
     * 获取评价详情
     */
    CourseReview getReviewById(Long reviewId);
    
    /**
     * 获取评价列表
     */
    Map<String, Object> getReviewList(String status, Long courseId, Long memberId, 
                                     Integer rating, Integer page, Integer size);
    
    /**
     * 根据课程获取评价
     */
    List<CourseReview> getReviewsByCourse(Long courseId);
    
    /**
     * 根据会员获取评价
     */
    List<CourseReview> getReviewsByMember(Long memberId);
    
    /**
     * 计算课程平均评分
     */
    Double getCourseAverageRating(Long courseId);
    
    /**
     * 获取课程评分分布
     */
    Map<Integer, Integer> getCourseRatingDistribution(Long courseId);
    
    /**
     * 获取最新评价
     */
    List<CourseReview> getLatestReviews(Integer limit);
    
    /**
     * 获取高分评价
     */
    List<CourseReview> getHighRatingReviews(Integer minRating, Integer limit);
    
    /**
     * 获取用户的课程报名列表
     */
    Map<String, Object> getMyEnrollments(Long memberId, String enrollmentStatus, 
                                        String courseType, String timeRange, 
                                        Integer page, Integer size);
}