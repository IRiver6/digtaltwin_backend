package com.packaging.twin.config;

import com.packaging.twin.service.OeeCalculationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 定时任务配置类
 * 用于配置和启用定时任务，特别是OEE（设备综合效率）计算相关的定时任务
 */
@Configuration          // 标记为配置类，用于配置Spring应用上下文
@EnableScheduling       // 启用Spring的定时任务功能
@RequiredArgsConstructor // 使用Lombok生成基于final字段的构造器
@Slf4j                 // 使用Lombok生成日志记录器
public class ScheduledTaskConfig {

    // 注入OEE计算服务
    private final OeeCalculationService oeeCalculationService;



    /**
     * 每小时执行的OEE计算任务
     * 使用cron表达式配置为每小时整点执行（0分0秒）
     */
    @Scheduled(cron = "0 0 * * * ?")  // cron表达式：每小时整点执行
    public void hourlyOeeCalculation() {
        // 记录任务开始日志
        log.info("Starting hourly OEE calculation...");
        try {
            // 获取当前日期和时间
            LocalDate today = LocalDate.now();
            int hour = LocalDateTime.now().getHour();
            // 调用服务计算所有设备的OEE
            oeeCalculationService.calculateOeeForAllDevices(today, hour);
            // 记录任务完成日志
            log.info("Hourly OEE calculation completed.");
        } catch (Exception e) {
            // 记录错误日志
            log.error("Failed to perform hourly OEE calculation", e);
        }
    }
}
