package com.example.controller;

import com.example.entity.EventEnrollment;
import com.example.entity.Member;
import com.example.entity.RestBean;
import com.example.service.EventManagementService;
import com.example.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动报名控制器 - 处理前端/api/event-enrollments请求
 */
@RestController
@RequestMapping("/api/event-enrollments")
@CrossOrigin(origins = "*")
public class EventEnrollmentController {

    @Autowired
    private EventManagementService eventManagementService;
    
    @Autowired
    private MemberService memberService;

    /**
     * 获取当前用户的报名记录
     */
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyEnrollments(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Principal principal) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (principal == null) {
                response.put("status", "failed");
                response.put("message", "未登录");
                return ResponseEntity.status(401).body(response);
            }
            
            // 从当前登录用户获取memberId
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                response.put("status", "failed");
                response.put("message", "会员信息不存在");
                return ResponseEntity.status(404).body(response);
            }
            
            Long memberId = Long.valueOf(member.getMemberId());
            List<EventEnrollment> enrollments = eventManagementService.getMemberEnrollments(memberId, status, page, size);
            
            // 添加调试日志
            System.out.println("=== 我的活动数据调试 ===");
            System.out.println("会员ID: " + memberId);
            System.out.println("返回记录数: " + (enrollments != null ? enrollments.size() : 0));
            if (enrollments != null && !enrollments.isEmpty()) {
                EventEnrollment first = enrollments.get(0);
                System.out.println("第一条记录: ");
                System.out.println("  eventName: " + first.getEventName());
                System.out.println("  eventType: " + first.getEventType());
                System.out.println("  startTime: " + first.getEventStartTime());
                System.out.println("  enrollmentStatus: " + first.getStatus());
                System.out.println("  pointsEarned: " + first.getPointsEarned());
                System.out.println("  rating: " + first.getRating());
                System.out.println("  enrollmentTime: " + first.getEnrollmentTime());
            }
            
            response.put("status", "success");
            response.put("data", enrollments);
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== 我的活动API异常调试 ===");
            System.out.println("异常类型: " + e.getClass().getSimpleName());
            System.out.println("异常消息: " + e.getMessage());
            e.printStackTrace();
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 报名活动
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> enrollEvent(
            @RequestParam Long eventId,
            Principal principal) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (principal == null) {
                response.put("status", "failed");
                response.put("message", "未登录");
                return ResponseEntity.status(401).body(response);
            }
            
            // 从当前登录用户获取memberId
            Member member = memberService.getMemberByNameOrEmail(principal.getName());
            if (member == null) {
                response.put("status", "failed");
                response.put("message", "会员信息不存在");
                return ResponseEntity.status(404).body(response);
            }
            
            Long memberId = Long.valueOf(member.getMemberId());
            EventEnrollment enrollment = eventManagementService.enrollEvent(eventId, memberId);
            response.put("status", "success");
            response.put("data", enrollment);
            response.put("message", "报名成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消报名
     */
    @DeleteMapping("/{enrollmentId}")
    public RestBean<String> cancelEnrollment(
            @PathVariable Long enrollmentId,
            @RequestParam(required = false) String reason) {
        try {
            boolean success = eventManagementService.cancelEnrollment(enrollmentId, reason);
            if (success) {
                return RestBean.success("取消报名成功");
            } else {
                return RestBean.failure(400, "取消报名失败");
            }
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    /**
     * 活动签到
     */
    @PostMapping("/{enrollmentId}/checkin")
    public RestBean<String> checkInEvent(@PathVariable Long enrollmentId) {
        try {
            boolean success = eventManagementService.checkInEvent(enrollmentId);
            if (success) {
                return RestBean.success("签到成功");
            } else {
                return RestBean.failure(400, "签到失败");
            }
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    /**
     * 完成活动
     */
    @PostMapping("/{enrollmentId}/complete")
    public RestBean<String> completeEvent(@PathVariable Long enrollmentId) {
        try {
            boolean success = eventManagementService.completeEvent(enrollmentId);
            if (success) {
                return RestBean.success("活动完成");
            } else {
                return RestBean.failure(400, "操作失败");
            }
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    /**
     * 获取活动的报名列表
     */
    @GetMapping("/event/{eventId}")
    public ResponseEntity<Map<String, Object>> getEventEnrollments(
            @PathVariable Long eventId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String approvalStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EventEnrollment> enrollments = eventManagementService.getEventEnrollments(eventId, status, approvalStatus, page, size);
            response.put("status", "success");
            response.put("data", enrollments);
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 审核功能已移除

    // 获取待审核列表功能已移除

    // 批量审核功能已移除

    /**
     * 活动评价
     */
    @PutMapping("/{enrollmentId}/rate")
    public RestBean<String> rateEvent(
            @PathVariable Long enrollmentId,
            @RequestBody Map<String, Object> ratingData) {
        try {
            Integer rating = (Integer) ratingData.get("rating");
            String feedback = (String) ratingData.get("feedback");
            
            if (rating == null || rating < 1 || rating > 5) {
                return RestBean.failure(400, "评分必须在1-5分之间");
            }
            
            // 使用EventEnrollmentMapper的updateRatingAndFeedback方法
            boolean success = eventManagementService.updateEnrollmentRating(enrollmentId, rating, feedback);
            if (success) {
                return RestBean.success("评价提交成功");
            } else {
                return RestBean.failure(400, "评价提交失败");
            }
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    /**
     * 获取报名统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getEnrollmentStatistics(
            @RequestParam(required = false) Long eventId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics;
            if (eventId != null) {
                statistics = eventManagementService.getEnrollmentStatistics(eventId);
            } else {
                statistics = eventManagementService.getEnrollmentStatistics();
            }
            response.put("status", "success");
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}