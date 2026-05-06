package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.service.DeviceAlarmService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 报警管理控制器
 * 提供报警信息的增删改查、确认、批量处理等功能
 */
@RestController
@RequestMapping("/api/v1/alarms")
@RequiredArgsConstructor
@Api(tags = "报警管理")
public class AlarmController {

    // 报警数据访问层
    private final DeviceAlarmMapper deviceAlarmMapper;
    // 报警服务层
    private final DeviceAlarmService deviceAlarmService;

    /**
     * 获取报警列表(分页)
     * @param page 页码，默认为1
     * @param size 每页大小，默认为10
     * @param severity 报警级别，可选参数
     * @param deviceId 设备ID，可选参数
     * @param startTime 开始时间，可选参数
     * @param endTime 结束时间，可选参数
     * @return 分页后的报警列表
     */
    @GetMapping
    @ApiOperation(value = "报警列表(分页)")
    public BaseResponse<Page<DeviceAlarm>> listAlarms(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        // 创建分页对象
        Page<DeviceAlarm> pageParam = new Page<>(page, size);
        // 创建查询条件构造器
        QueryWrapper<DeviceAlarm> queryWrapper = new QueryWrapper<>();

        // 添加查询条件
        if (severity != null && !severity.isEmpty()) {
            queryWrapper.eq("severity", severity);
        }
        if (deviceId != null && !deviceId.isEmpty()) {
            queryWrapper.eq("device_id", deviceId);
        }
        if (startTime != null) {
            queryWrapper.ge("trigger_time", startTime);
        }
        if (endTime != null) {
            queryWrapper.le("trigger_time", endTime);
        }

        // 按触发时间降序排序
        queryWrapper.orderByDesc("trigger_time");
        // 执行分页查询
        Page<DeviceAlarm> result = deviceAlarmMapper.selectPage(pageParam, queryWrapper);
        return ResultUtils.success(result);
    }

    /**
     * 获取报警详情
     * @param id 报警ID
     * @return 报警详情
     * @throws BusinessException 当报警记录不存在时抛出
     */
    @GetMapping("/{id}")
    @ApiOperation(value = "报警详情")
    public BaseResponse<DeviceAlarm> getAlarmById(@PathVariable Long id) {
        DeviceAlarm alarm = deviceAlarmMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警记录不存在");
        }
        return ResultUtils.success(alarm);
    }

    /**
     * 确认报警
     * @param id 报警ID
     * @return 确认结果
     * @throws BusinessException 当报警记录不存在时抛出
     */
    @PutMapping("/{id}/confirm")
    @ApiOperation(value = "确认报警")
    public BaseResponse<Boolean> confirmAlarm(@PathVariable Long id) {
        DeviceAlarm alarm = deviceAlarmMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警记录不存在");
        }
        // 设置确认时间为当前时间
        alarm.setResolvedTime(LocalDateTime.now());
        return ResultUtils.success(deviceAlarmMapper.updateById(alarm) > 0);
    }

    /**
     * 删除报警
     * @param id 报警ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除报警")
    public BaseResponse<Boolean> deleteAlarm(@PathVariable Long id) {
        return ResultUtils.success(deviceAlarmMapper.deleteById(id) > 0);
    }

    /**
     * 批量确认报警
     * @param alarmIds 报警ID列表
     * @return 成功确认的报警数量
     */
    @PostMapping("/batch/confirm")
    @ApiOperation(value = "批量确认报警")
    public BaseResponse<Integer> batchConfirm(@RequestBody List<Long> alarmIds) {
        int count = 0;
        // 遍历报警ID列表，逐个确认
        for (Long id : alarmIds) {
            DeviceAlarm alarm = deviceAlarmMapper.selectById(id);
            if (alarm != null && alarm.getResolvedTime() == null) {
                alarm.setResolvedTime(LocalDateTime.now());
                if (deviceAlarmMapper.updateById(alarm) > 0) {
                    count++;
                }
            }
        }
        return ResultUtils.success(count);
    }

    /**
     * 批量清除已确认报警
     * @param request 包含报警ID列表的Map
     * @return 成功清除的报警数量
     */
    @PostMapping("/batch/clear")
    @ApiOperation(value = "批量清除已确认报警")
    public BaseResponse<Integer> batchClear(@RequestBody Map<String, List<Long>> request) {
        List<Long> alarmIds = request.get("alarmIds");
        if (alarmIds == null || alarmIds.isEmpty()) {
            return ResultUtils.success(0);
        }
        int count = 0;
        // 遍历报警ID列表，逐个清除已确认的报警
        for (Long id : alarmIds) {
            DeviceAlarm alarm = deviceAlarmMapper.selectById(id);
            if (alarm != null && alarm.getResolvedTime() != null) {
                if (deviceAlarmMapper.deleteById(id) > 0) {
                    count++;
                }
            }
        }
        return ResultUtils.success(count);
    }

    /**
     * 获取今日告警记录
     * @param limit 返回记录数限制，默认为50
     * @return 今日报警列表
     */
    @GetMapping("/today")
    @ApiOperation(value = "今日告警记录")
    public BaseResponse<List<DeviceAlarm>> getTodayAlarms(
            @RequestParam(defaultValue = "50") int limit) {
        // 获取今日的开始和结束时间
        LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusSeconds(1);

        // 查询今日的报警记录
        List<DeviceAlarm> alarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
                        .orderByDesc("trigger_time")
                        .last("LIMIT " + limit)
        );
        return ResultUtils.success(alarms);
    }

    /**
     * 获取当前活跃告警
     * @return 当前未确认的报警列表
     */
    @GetMapping("/current")
    @ApiOperation(value = "当前活跃告警")
    public BaseResponse<List<DeviceAlarm>> getCurrentAlarms() {
        // 查询未确认的报警记录
        List<DeviceAlarm> alarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .isNull("resolved_time")
                        .orderByDesc("trigger_time")
                        .last("LIMIT 20")
        );
        return ResultUtils.success(alarms);
    }
}