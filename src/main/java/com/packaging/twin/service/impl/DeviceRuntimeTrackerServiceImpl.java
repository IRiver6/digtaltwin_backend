package com.packaging.twin.service.impl;

import com.packaging.twin.model.vo.DeviceRuntimeStats;
import com.packaging.twin.service.DeviceRuntimeTrackerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class DeviceRuntimeTrackerServiceImpl implements DeviceRuntimeTrackerService {

    private static class DeviceStateRecord {
        String deviceId;
        String currentState;
        Instant stateStartTime;
        long totalRuntimeSeconds;
        long totalStopTimeSeconds;
        long totalIdleTimeSeconds;
        Map<String, Long> stateDurations = new HashMap<>();
    }

    private final Map<String, DeviceStateRecord> deviceStateMap = new ConcurrentHashMap<>();

    @Override
    public void recordStateChange(String deviceId, String oldState, String newState, Instant time) {
        DeviceStateRecord record = deviceStateMap.computeIfAbsent(deviceId, k -> {
            DeviceStateRecord newRecord = new DeviceStateRecord();
            newRecord.deviceId = deviceId;
            newRecord.currentState = newState;
            newRecord.stateStartTime = time;
            return newRecord;
        });

        if (oldState != null && !oldState.equals(newState)) {
            Duration duration = Duration.between(record.stateStartTime, time);
            long seconds = duration.getSeconds();

            record.stateDurations.merge(oldState, seconds, Long::sum);
            updateTimeCounters(record, oldState, seconds);

            log.debug("Device {} state changed from {} to {}, duration: {}s", 
                    deviceId, oldState, newState, seconds);
        }

        record.currentState = newState;
        record.stateStartTime = time;
    }

    private void updateTimeCounters(DeviceStateRecord record, String state, long seconds) {
        if ("running".equalsIgnoreCase(state)) {
            record.totalRuntimeSeconds += seconds;
        } else if ("stopped".equalsIgnoreCase(state) || "alarm".equalsIgnoreCase(state)) {
            record.totalStopTimeSeconds += seconds;
        } else if ("idle".equalsIgnoreCase(state)) {
            record.totalIdleTimeSeconds += seconds;
        }
    }

    @Override
    public DeviceRuntimeStats getRuntimeStats(String deviceId, Instant startTime, Instant endTime) {
        DeviceStateRecord record = deviceStateMap.get(deviceId);
        if (record == null) {
            return new DeviceRuntimeStats(deviceId);
        }

        DeviceRuntimeStats stats = new DeviceRuntimeStats(deviceId);
        stats.setTotalRuntimeSeconds(record.totalRuntimeSeconds);
        stats.setTotalStopTimeSeconds(record.totalStopTimeSeconds);
        stats.setTotalIdleTimeSeconds(record.totalIdleTimeSeconds);
        stats.setStateDurations(new HashMap<>(record.stateDurations));

        long total = record.totalRuntimeSeconds + record.totalStopTimeSeconds + record.totalIdleTimeSeconds;
        if (total > 0) {
            stats.setAvailabilityRate((double) record.totalRuntimeSeconds / total * 100);
        }

        return stats;
    }

    @Override
    public Map<String, DeviceRuntimeStats> getAllRuntimeStats(Instant startTime, Instant endTime) {
        Map<String, DeviceRuntimeStats> result = new HashMap<>();
        for (String deviceId : deviceStateMap.keySet()) {
            result.put(deviceId, getRuntimeStats(deviceId, startTime, endTime));
        }
        return result;
    }
}
