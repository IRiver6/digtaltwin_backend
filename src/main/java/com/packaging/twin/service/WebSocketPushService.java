package com.packaging.twin.service;

import com.packaging.twin.config.NativeWebSocketHandler;
import com.packaging.twin.model.entity.DeviceAlarm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketPushService {

    private final SimpMessagingTemplate messagingTemplate;
    private final NativeWebSocketHandler nativeWebSocketHandler;

    private final Map<String, Map<String, Object>> deviceLatestState = new ConcurrentHashMap<>();

    private volatile long lastProductionDataPushTime = 0;
    private static final long PUSH_INTERVAL_MS = 1000; // 降低到1秒，让更新更及时

    public void sendDeviceUpdate(String deviceId, Map<String, Object> newData) {
        Map<String, Object> latestState = deviceLatestState.getOrDefault(deviceId, new HashMap<>());
        Map<String, Object> changes = computeChanges(latestState, newData);

        if (!changes.isEmpty()) {
            Map<String, Object> payload = new HashMap<>();
            payload.put("type", "deviceUpdate");
            payload.put("deviceId", deviceId);
            payload.put("timestamp", Instant.now().toString());
            payload.put("changes", changes);

            messagingTemplate.convertAndSend("/topic/devices/" + deviceId, payload);
            nativeWebSocketHandler.broadcast("deviceUpdate", payload);
            log.debug("Device update sent for {}: {}", deviceId, changes);
        }

        deviceLatestState.put(deviceId, new HashMap<>(newData));
    }

    public void sendFullDeviceState(String deviceId, Map<String, Object> fullState) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "deviceUpdate");
        payload.put("deviceId", deviceId);
        payload.put("timestamp", Instant.now().toString());
        payload.put("changes", fullState);

        messagingTemplate.convertAndSend("/topic/devices/" + deviceId, payload);
        nativeWebSocketHandler.broadcast("deviceUpdate", payload);
        deviceLatestState.put(deviceId, new HashMap<>(fullState));
    }

    private Map<String, Object> computeChanges(Map<String, Object> oldState, Map<String, Object> newState) {
        Map<String, Object> changes = new HashMap<>();
        for (Map.Entry<String, Object> entry : newState.entrySet()) {
            if (!Objects.equals(entry.getValue(), oldState.get(entry.getKey()))) {
                changes.put(entry.getKey(), entry.getValue());
            }
        }
        return changes;
    }

    public void sendAlarm(DeviceAlarm alarm) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "alarm");
        payload.put("id", alarm.getAlarmId());
        payload.put("device", alarm.getDeviceId());
        //payload.put("deviceName", alarm.getDeviceName());
        payload.put("message", alarm.getAlarmMessage());
        payload.put("level", alarm.getSeverity());
        payload.put("alarmCode", alarm.getAlarmCode());
        payload.put("timestamp", alarm.getTriggerTime() != null ? alarm.getTriggerTime().toString() : Instant.now().toString());

        messagingTemplate.convertAndSend("/topic/alarms", payload);
        nativeWebSocketHandler.broadcast("alarm.new", payload);
        log.info("Alarm sent: {} - {}", alarm.getDeviceId(), alarm.getAlarmMessage());
    }

    public void sendDeviceStatus(String deviceId, String status, Map<String, Object> extraData) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "deviceStatus");
        payload.put("deviceName", deviceId);
        payload.put("status", status);
        if (extraData != null) {
            payload.putAll(extraData);
        }
        payload.put("timestamp", Instant.now().toString());

        messagingTemplate.convertAndSend("/topic/devices/status", payload);
        nativeWebSocketHandler.broadcast("device.status", payload);
        log.debug("Device status sent: {} - {}", deviceId, status);
    }

    public void sendProductionData(Map<String, Object> productionData) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastProductionDataPushTime >= PUSH_INTERVAL_MS) {
            Map<String, Object> payload = new HashMap<>();
            payload.put("topic", "production.data");
            payload.put("timestamp", Instant.now().toString());
            payload.put("data", productionData);

            messagingTemplate.convertAndSend("/topic/production.data", payload);
            nativeWebSocketHandler.broadcast("production.data", productionData);
            lastProductionDataPushTime = currentTime;
            log.debug("Production data sent: {}", productionData);
        }
    }

    public boolean shouldPushProductionData() {
        return System.currentTimeMillis() - lastProductionDataPushTime >= PUSH_INTERVAL_MS;
    }

    public Map<String, Map<String, Object>> getAllDeviceLatestState() {
        return new ConcurrentHashMap<>(deviceLatestState);
    }

    public Map<String, Object> getDeviceLatestState(String deviceId) {
        return deviceLatestState.get(deviceId);
    }
}