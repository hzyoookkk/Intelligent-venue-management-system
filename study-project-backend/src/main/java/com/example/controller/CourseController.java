package com.example.controller;

import com.example.entity.Course;
import com.example.entity.Schedule;
import com.example.entity.CourseEnrollment;
import com.example.entity.CourseReview;
import com.example.entity.RestBean;
import com.example.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Course控制器 - 处理前端/api/courses请求
 */
@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "*")
public class CourseController {

    @Autowired
    private CourseService courseService;

    // ==================== 课程管理 ====================

    /**
     * 获取课程列表（公开访问）
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getCourseList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String courseType,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result;
            
            // 处理搜索关键词
            if (keyword != null && !keyword.trim().isEmpty()) {
                List<Course> courses = courseService.searchCourses(keyword);
                Map<String, Object> data = new HashMap<>();
                data.put("courses", courses);
                data.put("total", courses.size());
                response.put("success", true);
                response.put("data", data);
                response.put("status", 200);
                response.put("message", "搜索课程成功");
            } else {
                result = courseService.getCourseList(status, courseType, difficulty, creatorId, page, size);
                Map<String, Object> data = new HashMap<>();
                data.put("courses", result.get("courses"));
                data.put("total", result.get("total"));
                response.put("success", true);
                response.put("data", data);
                response.put("status", 200);
                response.put("message", "获取课程列表成功");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取课程列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取课程详情
     */
    @GetMapping("/{courseId}")
    public ResponseEntity<Map<String, Object>> getCourseDetail(@PathVariable Long courseId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Course course = courseService.getCourseById(courseId);
            if (course == null) {
                response.put("success", false);
                response.put("message", "课程不存在");
                return ResponseEntity.notFound().build();
            }
            
            // 获取课程评分信息
            Double averageRating = courseService.getCourseAverageRating(courseId);
            Map<Integer, Integer> ratingDistribution = courseService.getCourseRatingDistribution(courseId);
            List<CourseReview> reviews = courseService.getReviewsByCourse(courseId);
            
            Map<String, Object> courseDetail = new HashMap<>();
            courseDetail.put("course", course);
            courseDetail.put("averageRating", averageRating);
            courseDetail.put("ratingDistribution", ratingDistribution);
            courseDetail.put("reviews", reviews);
            
            response.put("success", true);
            response.put("data", courseDetail);
            response.put("message", "获取课程详情成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取课程详情失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 创建课程
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createCourse(@RequestBody Course course) {
        Map<String, Object> response = new HashMap<>();
        try {
            Course createdCourse = courseService.createCourse(course);
            response.put("success", true);
            response.put("data", createdCourse);
            response.put("message", "创建课程成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 更新课程信息
     */
    @PutMapping("/{courseId}")
    public ResponseEntity<Map<String, Object>> updateCourse(
            @PathVariable Long courseId, @RequestBody Course course) {
        Map<String, Object> response = new HashMap<>();
        try {
            course.setCourseId(courseId);
            Course updatedCourse = courseService.updateCourse(course);
            response.put("success", true);
            response.put("data", updatedCourse);
            response.put("message", "更新课程成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 激活课程
     */
    @PostMapping("/{courseId}/activate")
    public ResponseEntity<Map<String, Object>> activateCourse(@PathVariable Long courseId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.activateCourse(courseId);
            response.put("success", success);
            response.put("message", success ? "激活课程成功" : "激活课程失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "激活课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 停用课程
     */
    @PostMapping("/{courseId}/deactivate")
    public ResponseEntity<Map<String, Object>> deactivateCourse(
            @PathVariable Long courseId, @RequestParam(required = false) String reason) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.deactivateCourse(courseId, reason);
            response.put("success", success);
            response.put("message", success ? "停用课程成功" : "停用课程失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "停用课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{courseId}")
    public ResponseEntity<Map<String, Object>> deleteCourse(@PathVariable Long courseId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.deleteCourse(courseId);
            response.put("success", success);
            response.put("message", success ? "删除课程成功" : "删除课程失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取热门课程
     */
    @GetMapping("/popular")
    public ResponseEntity<Map<String, Object>> getPopularCourses(
            @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Course> courses = courseService.getPopularCourses(limit);
            response.put("success", true);
            response.put("data", courses);
            response.put("message", "获取热门课程成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取热门课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==================== 排课管理 ====================

    /**
     * 获取排课列表
     */
    @GetMapping("/schedules")
    public ResponseEntity<Map<String, Object>> getScheduleList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            LocalDate scheduleDate = null;
            if (date != null && !date.trim().isEmpty()) {
                scheduleDate = LocalDate.parse(date);
            }
            
            Map<String, Object> result = courseService.getScheduleList(status, courseId, scheduleDate, page, size);
            response.put("success", true);
            response.put("data", result);
            response.put("message", "获取排课列表成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取排课列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取特定课程的排期列表
     */
    @GetMapping("/{courseId}/schedules")
    public ResponseEntity<Map<String, Object>> getCourseSchedules(
            @PathVariable Long courseId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            LocalDate scheduleDate = null;
            if (date != null && !date.trim().isEmpty()) {
                scheduleDate = LocalDate.parse(date);
            }
            
            Map<String, Object> result = courseService.getScheduleList(status, courseId, scheduleDate, page, size);
            response.put("success", true);
            response.put("data", result);
            response.put("message", "获取课程排期列表成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取课程排期列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取排课详情
     */
    @GetMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, Object>> getScheduleDetail(@PathVariable Long scheduleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Schedule schedule = courseService.getScheduleById(scheduleId);
            if (schedule == null) {
                response.put("success", false);
                response.put("message", "排课不存在");
                return ResponseEntity.notFound().build();
            }
            
            // 获取报名列表
            List<CourseEnrollment> enrollments = courseService.getEnrollmentsBySchedule(scheduleId);
            
            Map<String, Object> scheduleDetail = new HashMap<>();
            scheduleDetail.put("schedule", schedule);
            scheduleDetail.put("enrollments", enrollments);
            
            response.put("success", true);
            response.put("data", scheduleDetail);
            response.put("message", "获取排课详情成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取排课详情失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 创建排课
     */
    @PostMapping("/schedules")
    public ResponseEntity<Map<String, Object>> createSchedule(@RequestBody Schedule schedule) {
        Map<String, Object> response = new HashMap<>();
        try {
            Schedule createdSchedule = courseService.createSchedule(schedule);
            response.put("success", true);
            response.put("data", createdSchedule);
            response.put("message", "创建排课成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建排课失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 更新排课信息
     */
    @PutMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, Object>> updateSchedule(
            @PathVariable Long scheduleId, @RequestBody Schedule schedule) {
        Map<String, Object> response = new HashMap<>();
        try {
            schedule.setScheduleId(scheduleId);
            Schedule updatedSchedule = courseService.updateSchedule(schedule);
            response.put("success", true);
            response.put("data", updatedSchedule);
            response.put("message", "更新排课成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新排课失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消排课
     */
    @PostMapping("/schedules/{scheduleId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelSchedule(
            @PathVariable Long scheduleId, @RequestParam(required = false) String reason) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.cancelSchedule(scheduleId, reason);
            response.put("success", success);
            response.put("message", success ? "取消排课成功" : "取消排课失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "取消排课失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除排课
     */
    @DeleteMapping("/schedules/{scheduleId}")
    public ResponseEntity<Map<String, Object>> deleteSchedule(@PathVariable Long scheduleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.deleteSchedule(scheduleId);
            response.put("success", success);
            response.put("message", success ? "删除排课成功" : "删除排课失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除排课失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取即将开始的排课
     */
    @GetMapping("/schedules/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingSchedules(
            @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Schedule> schedules = courseService.getUpcomingSchedules(limit);
            response.put("success", true);
            response.put("data", schedules);
            response.put("message", "获取即将开始的排课成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取即将开始的排课失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==================== 报名管理 ====================

    /**
     * 课程报名
     */
    @PostMapping("/schedules/{scheduleId}/enroll")
    public ResponseEntity<Map<String, Object>> enrollCourse(
            @PathVariable Long scheduleId, @RequestParam Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            CourseEnrollment enrollment = courseService.enrollCourse(scheduleId, memberId);
            response.put("success", true);
            response.put("data", enrollment);
            response.put("message", "报名成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "报名失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消报名
     */
    @PostMapping("/enrollments/{enrollmentId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelEnrollment(
            @PathVariable Long enrollmentId, @RequestBody(required = false) Map<String, String> requestBody) {
        String reason = requestBody != null ? requestBody.get("reason") : null;
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.cancelEnrollment(enrollmentId, reason);
            response.put("success", success);
            response.put("message", success ? "取消报名成功" : "取消报名失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "取消报名失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 课程签到
     */
    @PostMapping("/enrollments/{enrollmentId}/checkin")
    public RestBean<String> checkInCourse(@PathVariable Long enrollmentId) {
        try {
            boolean success = courseService.checkInCourse(enrollmentId);
            if (success) {
                return RestBean.success("签到成功");
            } else {
                return RestBean.failure(400, "签到失败");
            }
        } catch (Exception e) {
            return RestBean.failure(400, "签到失败: " + e.getMessage());
        }
    }

    /**
     * 完成课程
     */
    @PostMapping("/enrollments/{enrollmentId}/complete")
    public ResponseEntity<Map<String, Object>> completeCourse(@PathVariable Long enrollmentId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = courseService.completeCourse(enrollmentId);
            response.put("success", success);
            response.put("message", success ? "完成课程成功" : "完成课程失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "完成课程失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取报名列表
     */
    @GetMapping("/enrollments")
    public ResponseEntity<Map<String, Object>> getEnrollmentList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = courseService.getEnrollmentList(status, memberId, scheduleId, page, size);
            response.put("success", true);
            response.put("data", result);
            response.put("message", "获取报名列表成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取报名列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取会员即将上课的报名
     */
    @GetMapping("/members/{memberId}/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingEnrollmentsByMember(@PathVariable Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CourseEnrollment> enrollments = courseService.getUpcomingEnrollmentsByMember(memberId);
            response.put("success", true);
            response.put("data", enrollments);
            response.put("message", "获取即将上课的报名成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取即将上课的报名失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取会员历史课程记录
     */
    @GetMapping("/members/{memberId}/history")
    public ResponseEntity<Map<String, Object>> getHistoryEnrollmentsByMember(@PathVariable Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CourseEnrollment> enrollments = courseService.getHistoryEnrollmentsByMember(memberId);
            response.put("success", true);
            response.put("data", enrollments);
            response.put("message", "获取历史课程记录成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取历史课程记录失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取当前用户的课程报名列表
     */
    @GetMapping("/my-enrollments")
    public ResponseEntity<Map<String, Object>> getMyEnrollments(
            @RequestParam(required = false) String enrollmentStatus,
            @RequestParam(required = false) String courseType,
            @RequestParam(required = false) String timeRange,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "X-Member-Id", required = false) Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 如果没有传递memberId，可以从session或token中获取
            if (memberId == null) {
                // 这里应该从认证信息中获取当前用户ID，暂时使用默认值
                memberId = 1L;
            }
            
            Map<String, Object> result = courseService.getMyEnrollments(memberId, enrollmentStatus, courseType, timeRange, page, size);
            response.put("success", true);
            response.put("data", result);
            response.put("message", "获取我的课程报名成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取我的课程报名失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==================== 评价管理 ====================

    /**
     * 创建课程评价
     */
    @PostMapping("/reviews")
    public ResponseEntity<Map<String, Object>> createReview(@RequestBody CourseReview review) {
        Map<String, Object> response = new HashMap<>();
        try {
            CourseReview createdReview = courseService.createReview(review);
            response.put("success", true);
            response.put("data", createdReview);
            response.put("message", "创建评价成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建评价失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取评价列表
     */
    @GetMapping("/reviews")
    public ResponseEntity<Map<String, Object>> getReviewList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = courseService.getReviewList(status, courseId, memberId, rating, page, size);
            response.put("success", true);
            response.put("data", result);
            response.put("message", "获取评价列表成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取评价列表失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取最新评价
     */
    @GetMapping("/reviews/latest")
    public ResponseEntity<Map<String, Object>> getLatestReviews(
            @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CourseReview> reviews = courseService.getLatestReviews(limit);
            response.put("success", true);
            response.put("data", reviews);
            response.put("message", "获取最新评价成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取最新评价失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取高分评价
     */
    @GetMapping("/reviews/high-rating")
    public ResponseEntity<Map<String, Object>> getHighRatingReviews(
            @RequestParam(defaultValue = "4") int minRating,
            @RequestParam(defaultValue = "10") int limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<CourseReview> reviews = courseService.getHighRatingReviews(minRating, limit);
            response.put("success", true);
            response.put("data", reviews);
            response.put("message", "获取高分评价成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取高分评价失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    

}