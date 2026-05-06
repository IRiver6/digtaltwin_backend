package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.mapper.AlarmRuleMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.model.entity.AlarmRule;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.service.DeviceAlarmService;
import com.packaging.twin.service.RuleEngineService;
import com.packaging.twin.service.WebSocketPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleEngineServiceImpl implements RuleEngineService {

    private final AlarmRuleMapper alarmRuleMapper;
    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceAlarmService deviceAlarmService;
    private final WebSocketPushService webSocketPushService;

    private final Set<String> recentAlarms = new HashSet<>();
    private static final long ALARM_COOLDOWN_MS = 5000;

    @Override
    public void evaluateRules(String deviceId, String deviceType, Map<String, Object> data) {
        List<AlarmRule> rules = alarmRuleMapper.selectByDeviceType(deviceType);
        if (rules == null || rules.isEmpty()) {
            return;
        }

        for (AlarmRule rule : rules) {
            if (!Boolean.TRUE.equals(rule.getEnabled())) {
                continue;
            }

            Object fieldValue = getFieldValue(data, rule.getField());
            if (fieldValue == null) {
                continue;
            }

            boolean triggered = evaluateCondition(rule, fieldValue);
            if (triggered) {
                String alarmKey = deviceId + "_" + rule.getRuleId();
                if (!isInCooldown(alarmKey)) {
                    triggerAlarm(deviceId, rule, fieldValue);
                    recentAlarms.add(alarmKey);
                    scheduleAlarmRemoval(alarmKey);
                }
            }
        }
    }

    @Override
    public void evaluateRules(String deviceId, Map<String, Object> data) {
        DeviceInfo deviceInfo = deviceInfoMapper.selectById(deviceId);
        if (deviceInfo != null) {
            evaluateRules(deviceId, deviceInfo.getDeviceType(), data);
        }
    }

    private Object getFieldValue(Map<String, Object> data, String field) {
        if (field == null || data == null) {
            return null;
        }

        String[] parts = field.split("\\.");
        Object current = data;

        for (String part : parts) {
            if (current instanceof Map) {
                current = ((Map<?, ?>) current).get(part);
            } else {
                return null;
            }
        }

        return current;
    }

    private boolean evaluateCondition(AlarmRule rule, Object actual) {
        if (!(actual instanceof Number)) {
            return false;
        }

        double actualValue = ((Number) actual).doubleValue();

        switch (rule.getOperator()) {
            case "GT":
                if (rule.getThresholdValue() == null) return false;
                return actualValue > Double.parseDouble(rule.getThresholdValue());
            case "LT":
                if (rule.getThresholdValue() == null) return false;
                return actualValue < Double.parseDouble(rule.getThresholdValue());
            case "EQ":
                if (rule.getThresholdValue() == null) return false;
                return Math.abs(actualValue - Double.parseDouble(rule.getThresholdValue())) < 0.001;
            case "BETWEEN":
                if (rule.getThresholdLow() == null || rule.getThresholdHigh() == null) return false;
                double low = Double.parseDouble(rule.getThresholdLow());
                double high = Double.parseDouble(rule.getThresholdHigh());
                return actualValue >= low && actualValue <= high;
            case "ABS_DIFF_GT":
                if (rule.getThresholdValue() == null) return false;
                double diff = actualValue - Double.parseDouble(rule.getThresholdValue());
                return Math.abs(diff) > Double.parseDouble(rule.getThresholdValue());
            default:
                log.warn("Unknown operator: {}", rule.getOperator());
                return false;
        }
    }

    private void triggerAlarm(String deviceId, AlarmRule rule, Object fieldValue) {
        DeviceAlarm alarm = new DeviceAlarm();
        alarm.setDeviceId(deviceId);
        alarm.setAlarmCode(rule.getRuleName());
        alarm.setAlarmMessage(buildAlarmMessage(rule, fieldValue));
        alarm.setSeverity(rule.getSeverity());
        alarm.setTriggerTime(LocalDateTime.now());

        deviceAlarmService.save(alarm);
        log.info("Alarm triggered: {} - {} - {}", deviceId, rule.getRuleName(), alarm.getAlarmMessage());

        webSocketPushService.sendAlarm(alarm);
    }

    private String buildAlarmMessage(AlarmRule rule, Object fieldValue) {
        StringBuilder sb = new StringBuilder();
        sb.append(rule.getRuleName()).append(": ");
        sb.append(rule.getField()).append("=").append(fieldValue);

        switch (rule.getOperator()) {
            case "GT":
                sb.append(" > ").append(rule.getThresholdValue());
                break;
            case "LT":
                sb.append(" < ").append(rule.getThresholdValue());
                break;
            case "EQ":
                sb.append(" = ").append(rule.getThresholdValue());
                break;
            case "BETWEEN":
                sb.append(" not in [").append(rule.getThresholdLow()).append(", ").append(rule.getThresholdHigh()).append("]");
                break;
            case "ABS_DIFF_GT":
                sb.append(" diff > ").append(rule.getThresholdValue());
                break;
        }

        return sb.toString();
    }

    private boolean isInCooldown(String alarmKey) {
        return recentAlarms.contains(alarmKey);
    }

    private void scheduleAlarmRemoval(String alarmKey) {
        new Thread(() -> {
            try {
                Thread.sleep(ALARM_COOLDOWN_MS);
                recentAlarms.remove(alarmKey);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
}