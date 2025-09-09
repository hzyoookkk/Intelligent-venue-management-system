package com.example.controller;

import com.example.entity.Event;
import com.example.entity.EventEnrollment;
import com.example.entity.RestBean;
import com.example.service.EventManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Activity控制器 - 整合到Event系统中
 * 提供Activity模块的向后兼容接口
 */
@RestController
@RequestMapping("/api/activity")
@CrossOrigin(origins = "*")
public class ActivityController {

    @Autowired
    private EventManagementService eventManagementService;

    // ==================== 活动管理接口 ====================

    /**
     * 创建活动
     */
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createActivity(@RequestBody Event activity) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 设置为积分活动
            if (activity.getPointsReward() == null) {
                activity.setPointsReward(0);
            }
            Event createdActivity = eventManagementService.createEvent(activity);
            response.put("status", "success");
            response.put("data", createdActivity);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 更新活动
     */
    @PutMapping("/update/{activityId}")
    public ResponseEntity<Map<String, Object>> updateActivity(@PathVariable Long activityId, @RequestBody Event activity) {
        Map<String, Object> response = new HashMap<>();
        try {
            activity.setEventId(activityId);
            Event updatedActivity = eventManagementService.updateEvent(activity);
            response.put("status", "success");
            response.put("data", updatedActivity);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 发布活动
     */
    @PostMapping("/publish/{activityId}")
    public ResponseEntity<Map<String, Object>> publishActivity(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            eventManagementService.updateEventStatus(activityId, "published");
            response.put("status", "success");
            response.put("message", "活动发布成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消活动
     */
    @PostMapping("/cancel/{activityId}")
    public ResponseEntity<Map<String, Object>> cancelActivity(@PathVariable Long activityId, @RequestParam String reason) {
        Map<String, Object> response = new HashMap<>();
        try {
            eventManagementService.cancelEvent(activityId, reason);
            response.put("status", "success");
            response.put("message", "活动取消成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除活动
     */
    @DeleteMapping("/delete/{activityId}")
    public ResponseEntity<Map<String, Object>> deleteActivity(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            eventManagementService.deleteEvent(activityId);
            response.put("status", "success");
            response.put("message", "活动删除成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取活动详情
     */
    @GetMapping("/{activityId}")
    public ResponseEntity<Map<String, Object>> getActivityById(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Event activity = eventManagementService.getEventById(activityId);
            response.put("status", "success");
            response.put("data", activity);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取活动列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> getActivityList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> activities;
            if (status != null) {
                activities = eventManagementService.getEventsByStatus(status);
            } else if (type != null) {
                activities = eventManagementService.getEventsByType(type);
            } else {
                // 只返回有积分奖励的活动
                activities = eventManagementService.getActivitiesWithPoints();
            }
            
            // 简单分页处理
            int start = (page - 1) * size;
            int end = Math.min(start + size, activities.size());
            List<Event> pagedActivities = activities.subList(start, end);
            
            response.put("status", "success");
            response.put("data", pagedActivities);
            response.put("total", activities.size());
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取即将开始的活动
     */
    @GetMapping("/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingActivities() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> activities = eventManagementService.getUpcomingEvents();
            response.put("status", "success");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // ==================== 活动参与接口 ====================

    /**
     * 活动报名
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerActivity(
            @RequestParam Long activityId, 
            @RequestParam Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            EventEnrollment enrollment = eventManagementService.enrollEvent(activityId, memberId);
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
    @PostMapping("/unregister")
    public ResponseEntity<Map<String, Object>> unregisterActivity(
            @RequestParam Long activityId, 
            @RequestParam Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 先查找报名记录
            List<EventEnrollment> enrollments = eventManagementService.getMemberEnrollments(memberId);
            EventEnrollment targetEnrollment = null;
            for (EventEnrollment enrollment : enrollments) {
                if (enrollment.getEventId().equals(activityId)) {
                    targetEnrollment = enrollment;
                    break;
                }
            }
            
            if (targetEnrollment == null) {
                response.put("status", "failed");
                response.put("message", "未找到报名记录");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 使用enrollmentId取消报名
            eventManagementService.cancelEnrollment(targetEnrollment.getEnrollmentId(), "用户主动取消");
            response.put("status", "success");
            response.put("message", "取消报名成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 活动签到
     */
    @PostMapping("/checkin")
    public RestBean<Map<String, Object>> checkinActivity(
            @RequestParam Long activityId, 
            @RequestParam Long memberId) {
        try {
            // 先查找报名记录
            List<EventEnrollment> enrollments = eventManagementService.getMemberEnrollments(memberId);
            EventEnrollment targetEnrollment = null;
            for (EventEnrollment enrollment : enrollments) {
                if (enrollment.getEventId().equals(activityId)) {
                    targetEnrollment = enrollment;
                    break;
                }
            }
            
            if (targetEnrollment == null) {
                return RestBean.failure(400, "未找到报名记录");
            }
            
            // 使用enrollmentId进行签到
            eventManagementService.checkInEvent(targetEnrollment.getEnrollmentId());
            
            // 签到成功后发放积分
            Event activity = eventManagementService.getEventById(activityId);
            Map<String, Object> result = new HashMap<>();
            result.put("message", "签到成功");
            
            if (activity.getPointsReward() != null && activity.getPointsReward() > 0) {
                eventManagementService.awardPoints(activityId, memberId, activity.getPointsReward());
                result.put("pointsEarned", activity.getPointsReward());
            }
            
            return RestBean.success(result);
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    /**
     * 活动评价
     */
    @PostMapping("/evaluate")
    public RestBean<String> evaluateActivity(
            @RequestParam Long activityId, 
            @RequestParam Long memberId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String feedback) {
        try {
            // 根据activityId和memberId查找报名记录
            List<EventEnrollment> enrollments = eventManagementService.getMemberEnrollments(memberId);
            EventEnrollment targetEnrollment = null;
            for (EventEnrollment enrollment : enrollments) {
                if (enrollment.getEventId().equals(activityId)) {
                    targetEnrollment = enrollment;
                    break;
                }
            }
            
            if (targetEnrollment == null) {
                return RestBean.failure(400, "未找到报名记录");
            }
            
            eventManagementService.updateEnrollmentRating(targetEnrollment.getEnrollmentId(), rating, feedback);
            return RestBean.success("评价成功");
        } catch (Exception e) {
            return RestBean.failure(400, e.getMessage());
        }
    }

    // ==================== 数据查询接口 ====================

    /**
     * 获取活动参与记录
     */
    @GetMapping("/{activityId}/participants")
    public ResponseEntity<Map<String, Object>> getActivityParticipants(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EventEnrollment> participants = eventManagementService.getEventEnrollments(activityId);
            response.put("status", "success");
            response.put("data", participants);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取会员参与的活动记录
     */
    @GetMapping("/member/{memberId}/activities")
    public ResponseEntity<Map<String, Object>> getMemberActivities(@PathVariable Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<EventEnrollment> activities = eventManagementService.getMemberEnrollments(memberId);
            response.put("status", "success");
            response.put("data", activities);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取会员活动统计信息
     */
    @GetMapping("/member/{memberId}/statistics")
    public ResponseEntity<Map<String, Object>> getMemberActivityStatistics(@PathVariable Long memberId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics = eventManagementService.getMemberStatistics(memberId);
            response.put("status", "success");
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取活动统计信息
     */
    @GetMapping("/{activityId}/statistics")
    public ResponseEntity<Map<String, Object>> getActivityStatistics(@PathVariable Long activityId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics = eventManagementService.getEventStatistics(activityId);
            response.put("status", "success");
            response.put("data", statistics);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取活动类型列表
     */
    @GetMapping("/types")
    public ResponseEntity<Map<String, Object>> getActivityTypes() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> types = eventManagementService.getEventTypes();
            response.put("status", "success");
            response.put("data", types);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取活动状态列表
     */
    @GetMapping("/statuses")
    public ResponseEntity<Map<String, Object>> getActivityStatuses() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> statuses = eventManagementService.getEventStatuses();
            response.put("status", "success");
            response.put("data", statuses);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}