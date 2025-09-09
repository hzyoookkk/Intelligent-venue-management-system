package com.example.controller;

import com.example.entity.Event;
import com.example.entity.EventEnrollment;
import com.example.service.EventManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Event控制器 - 处理前端/api/events请求
 */
@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventManagementService eventManagementService;

    /**
     * 获取活动列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getEventList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean createdByMe) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> events;
            
            // 处理搜索关键词
            if (keyword != null && !keyword.trim().isEmpty()) {
                events = eventManagementService.searchEvents(keyword);
            }
            // 处理状态筛选
            else if (status != null && !status.trim().isEmpty()) {
                // 支持多状态查询，如"published,ongoing,completed"
                if (status.contains(",")) {
                    events = eventManagementService.getEventList(null, type, creatorId, null, null);
                    String[] statusArray = status.split(",");
                    events = events.stream()
                            .filter(event -> {
                                for (String s : statusArray) {
                                    if (s.trim().equals(event.getStatus())) {
                                        return true;
                                    }
                                }
                                return false;
                            })
                            .collect(java.util.stream.Collectors.toList());
                } else {
                    events = eventManagementService.getEventsByStatus(status);
                }
            }
            // 处理类型筛选
            else if (type != null && !type.trim().isEmpty()) {
                events = eventManagementService.getEventsByType(type);
            }
            // 获取所有活动
            else {
                events = eventManagementService.getEventList(null, null, creatorId, null, null);
            }
            
            // 简单分页处理
            int total = events.size();
            int start = (page - 1) * size;
            int end = Math.min(start + size, total);
            
            if (start < total) {
                events = events.subList(start, end);
            } else {
                events = new java.util.ArrayList<>();
            }
            
            response.put("status", "success");
            response.put("data", events);
            response.put("total", total);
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
     * 根据ID获取活动详情
     */
    @GetMapping("/{eventId}")
    public ResponseEntity<Map<String, Object>> getEventById(@PathVariable Long eventId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Event event = eventManagementService.getEventById(eventId);
            if (event != null) {
                response.put("status", "success");
                response.put("data", event);
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "failed");
                response.put("message", "活动不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 创建活动
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createEvent(@RequestBody Event event) {
        Map<String, Object> response = new HashMap<>();
        try {
            Event createdEvent = eventManagementService.createEvent(event);
            response.put("status", "success");
            response.put("data", createdEvent);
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
    @PutMapping
    public ResponseEntity<Map<String, Object>> updateEvent(@RequestBody Event event) {
        Map<String, Object> response = new HashMap<>();
        try {
            Event updatedEvent = eventManagementService.updateEvent(event);
            response.put("status", "success");
            response.put("data", updatedEvent);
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
    @PostMapping("/{eventId}/publish")
    public ResponseEntity<Map<String, Object>> publishEvent(@PathVariable Long eventId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = eventManagementService.publishEvent(eventId);
            if (success) {
                response.put("status", "success");
                response.put("message", "活动发布成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "failed");
                response.put("message", "活动发布失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消活动
     */
    @PostMapping("/{eventId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelEvent(
            @PathVariable Long eventId,
            @RequestParam(required = false) String reason) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = eventManagementService.cancelEvent(eventId, reason);
            if (success) {
                response.put("status", "success");
                response.put("message", "活动取消成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "failed");
                response.put("message", "活动取消失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 删除活动
     */
    @DeleteMapping("/{eventId}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable Long eventId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = eventManagementService.deleteEvent(eventId);
            if (success) {
                response.put("status", "success");
                response.put("message", "活动删除成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "failed");
                response.put("message", "活动删除失败");
                return ResponseEntity.badRequest().body(response);
            }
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
    public ResponseEntity<Map<String, Object>> getUpcomingEvents() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> events = eventManagementService.getUpcomingEvents();
            response.put("status", "success");
            response.put("data", events);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取正在进行的活动
     */
    @GetMapping("/ongoing")
    public ResponseEntity<Map<String, Object>> getOngoingEvents() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> events = eventManagementService.getOngoingEvents();
            response.put("status", "success");
            response.put("data", events);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取热门活动
     */
    @GetMapping("/popular")
    public ResponseEntity<Map<String, Object>> getPopularEvents(
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> events = eventManagementService.getPopularEvents(limit);
            response.put("status", "success");
            response.put("data", events);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 搜索活动
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchEvents(
            @RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Event> events = eventManagementService.searchEvents(keyword);
            response.put("status", "success");
            response.put("data", events);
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
    @GetMapping("/{eventId}/statistics")
    public ResponseEntity<Map<String, Object>> getEventStatistics(@PathVariable Long eventId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> statistics = eventManagementService.getEventStatistics(eventId);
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
     * 手动更新活动状态
     */
    @PostMapping("/update-statuses")
    public ResponseEntity<Map<String, Object>> updateEventStatuses() {
        Map<String, Object> response = new HashMap<>();
        try {
            eventManagementService.updateEventStatuses();
            response.put("status", "success");
            response.put("message", "活动状态更新成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "failed");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}