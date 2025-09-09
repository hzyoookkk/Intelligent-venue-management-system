package com.example.task;

import com.example.service.EventManagementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 活动状态自动更新定时任务
 */
@Component
public class EventStatusUpdateTask {
    
    private static final Logger logger = LoggerFactory.getLogger(EventStatusUpdateTask.class);
    
    @Autowired
    private EventManagementService eventManagementService;
    
    /**
     * 每分钟执行一次活动状态更新
     * 检查并更新活动状态：published -> ongoing -> completed
     */
    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    public void updateEventStatuses() {
        try {
            logger.info("开始执行活动状态自动更新任务");
            eventManagementService.updateEventStatuses();
            logger.info("活动状态自动更新任务执行完成");
        } catch (Exception e) {
            logger.error("活动状态自动更新任务执行失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 每天凌晨2点执行一次全面的状态检查
     * 作为备用机制，确保没有遗漏的状态更新
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void dailyEventStatusCheck() {
        try {
            logger.info("开始执行每日活动状态检查任务");
            eventManagementService.updateEventStatuses();
            logger.info("每日活动状态检查任务执行完成");
        } catch (Exception e) {
            logger.error("每日活动状态检查任务执行失败: {}", e.getMessage(), e);
        }
    }
}