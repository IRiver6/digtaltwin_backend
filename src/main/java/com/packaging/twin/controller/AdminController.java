package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统管理控制器
 * 提供系统管理相关的API接口，包括历史数据清理和系统信息查询等功能
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Api(value = "系统管理")
@Slf4j
public class AdminController {

    /**
     * 设备报警数据访问层
     * 用于处理设备报警相关的数据库操作
     */
    private final DeviceAlarmMapper deviceAlarmMapper;
    /**
     * 设备当前状态数据访问层
     * 用于处理设备当前状态相关的数据库操作
     */
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;

    /**
     * 清理历史数据接口
     * 可根据指定时间清理报警数据和设备状态数据
     *
     * @param beforeTime 清理时间点，默认为当前时间前7天
     * @param clearAlarms 是否清理报警数据
     * @param clearStatuses 是否清理状态数据
     * @return 返回清理结果，包括删除的记录数和清理时间等信息
     */
    @DeleteMapping("/historical-data")
    @ApiOperation(value = "清理历史数据")
    public BaseResponse<Map<String, Object>> clearHistoricalData(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime beforeTime,
            @RequestParam(required = false) Boolean clearAlarms,
            @RequestParam(required = false) Boolean clearStatuses) {

        // 如果未指定清理时间，默认清理7天前的数据
        if (beforeTime == null) {
            beforeTime = LocalDateTime.now().minusDays(7);
        }

        // 初始化结果集和计数器
        Map<String, Object> result = new HashMap<>();
        int alarmDeleted = 0;
        int statusDeleted = 0;

        // 如果需要清理报警数据
        if (Boolean.TRUE.equals(clearAlarms)) {
            alarmDeleted = deviceAlarmMapper.delete(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.packaging.twin.model.entity.DeviceAlarm>()
                            .lt("trigger_time", beforeTime)
            );
        }

        // 如果需要清理状态数据
        if (Boolean.TRUE.equals(clearStatuses)) {
            statusDeleted = deviceCurrentStatusMapper.delete(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.packaging.twin.model.entity.DeviceCurrentStatus>()
                            .lt("update_time", beforeTime)
            );
        }

        // 构建返回结果
        result.put("alarmDeleted", alarmDeleted);
        result.put("statusDeleted", statusDeleted);
        result.put("beforeTime", beforeTime.toString());
        result.put("message", "清理完成");

        // 记录清理日志
        log.info("Historical data cleared: {} alarms, {} statuses before {}", alarmDeleted, statusDeleted, beforeTime);

        return ResultUtils.success(result);
    }

    /**
     * 获取系统信息接口
     * 返回当前系统的运行状态和基本信息
     *
     * @return 包含系统时间、Java版本、操作系统、内存使用情况和处理器数量等信息
     */
    @GetMapping("/system-info")
   @ApiOperation(value = "系统信息")
    public BaseResponse<Map<String, Object>> getSystemInfo() {
        // 初始化系统信息Map
        Map<String, Object> info = new HashMap<>();

        // 添加系统时间戳
        info.put("timestamp", System.currentTimeMillis());
        // 添加Java版本信息
        info.put("javaVersion", System.getProperty("java.version"));
        // 添加操作系统名称
        info.put("osName", System.getProperty("os.name"));
        // 添加总内存大小
        info.put("totalMemory", Runtime.getRuntime().totalMemory());
        // 添加可用内存大小
        info.put("freeMemory", Runtime.getRuntime().freeMemory());
        // 添加可用处理器数量
        info.put("availableProcessors", Runtime.getRuntime().availableProcessors());

        return ResultUtils.success(info);
    }
}