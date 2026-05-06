package com.packaging.twin.service;

import com.packaging.twin.model.vo.DeviceRuntimeStats;

import java.time.Instant;
import java.util.Map;

public interface DeviceRuntimeTrackerService {

    void recordStateChange(String deviceId, String oldState, String newState, Instant time);

    DeviceRuntimeStats getRuntimeStats(String deviceId, Instant startTime, Instant endTime);

    Map<String, DeviceRuntimeStats> getAllRuntimeStats(Instant startTime, Instant endTime);
}
