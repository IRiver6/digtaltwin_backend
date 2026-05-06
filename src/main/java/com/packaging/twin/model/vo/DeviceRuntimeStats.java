package com.packaging.twin.model.vo;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class DeviceRuntimeStats {
    private String deviceId;
    private long totalRuntimeSeconds;
    private long totalStopTimeSeconds;
    private long totalIdleTimeSeconds;
    private double availabilityRate;
    private Map<String, Long> stateDurations = new HashMap<>();

    public DeviceRuntimeStats(String deviceId) {
        this.deviceId = deviceId;
    }
}
