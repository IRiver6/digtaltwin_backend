package com.packaging.twin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.model.entity.AlarmRule;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.service.AlarmRuleService;
import com.packaging.twin.service.WebSocketPushService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alarm-rules")
@RequiredArgsConstructor
@Api(tags = "报警规则管理")
public class AlarmRuleController {

    private final AlarmRuleService alarmRuleService;
    private final DeviceAlarmMapper deviceAlarmMapper;
    private final WebSocketPushService webSocketPushService;

    @GetMapping
    @ApiOperation(value = "查询规则列表")
    public BaseResponse<Page<AlarmRule>> listRules(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResultUtils.success(alarmRuleService.listByPage(page, size));
    }

    @PostMapping
    @ApiOperation(value = "创建规则")
    public BaseResponse<Boolean> createRule(@RequestBody AlarmRule rule) {
        return ResultUtils.success(alarmRuleService.save(rule));
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "更新规则")
    public BaseResponse<Boolean> updateRule(@PathVariable Long id, @RequestBody AlarmRule rule) {
        rule.setRuleId(id);
        return ResultUtils.success(alarmRuleService.update(rule));
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除规则")
    public BaseResponse<Boolean> deleteRule(@PathVariable Long id) {
        return ResultUtils.success(alarmRuleService.delete(id));
    }

    @PostMapping("/{id}/enable")
    @ApiOperation(value = "启用规则")
    public BaseResponse<Boolean> enableRule(@PathVariable Long id) {
        return ResultUtils.success(alarmRuleService.enable(id, true));
    }

    @PostMapping("/{id}/disable")
    @ApiOperation(value = "禁用规则")
    public BaseResponse<Boolean> disableRule(@PathVariable Long id) {
        return ResultUtils.success(alarmRuleService.enable(id, false));
    }

    @PostMapping("/simulate/alarm")
    @ApiOperation(value = "模拟触发报警")
    public BaseResponse<Boolean> simulateAlarm(@RequestBody Map<String, String> request) {
        String deviceId = request.get("deviceId");
        String alarmCode = request.get("alarmCode");

        if (deviceId == null || alarmCode == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "deviceId和alarmCode不能为空");
        }

        DeviceAlarm alarm = new DeviceAlarm();
        alarm.setDeviceId(deviceId);
        alarm.setAlarmCode(alarmCode);
        alarm.setAlarmMessage("模拟报警: " + alarmCode);
        alarm.setSeverity("warning");
        alarm.setTriggerTime(LocalDateTime.now());

        deviceAlarmMapper.insert(alarm);

        webSocketPushService.sendAlarm(alarm);

        return ResultUtils.success(true);
    }
}