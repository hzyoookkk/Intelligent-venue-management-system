package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @GetMapping("/events")
    public List<Map<String, Object>> getEvents() {
        String sql = "SELECT event_id, name, event_type FROM events LIMIT 10";
        return jdbcTemplate.queryForList(sql);
    }
    
    @GetMapping("/enrollments")
    public List<Map<String, Object>> getEnrollments() {
        String sql = "SELECT enrollment_id, event_id, memberId, status FROM event_enrollments WHERE memberId = 4";
        return jdbcTemplate.queryForList(sql);
    }
    
    @GetMapping("/join-test")
    public List<Map<String, Object>> getJoinTest() {
        String sql = "SELECT ee.enrollment_id, ee.event_id, ee.memberId, ee.status, " +
                    "e.name as eventName, e.event_type as eventType, e.start_time as eventStartTime " +
                    "FROM event_enrollments ee " +
                    "LEFT JOIN events e ON ee.event_id = e.event_id " +
                    "WHERE ee.memberId = 4";
        return jdbcTemplate.queryForList(sql);
    }
}