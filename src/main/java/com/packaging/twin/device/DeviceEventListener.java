package com.packaging.twin.device;

import com.packaging.twin.model.BaseDeviceTwin;
import java.util.Map;

public interface DeviceEventListener {
    void onStateChanged(String from, String to);
    void onAlarm(BaseDeviceTwin.Alarm alarm);
    void onCycleCompleted(Map<String, Object> data);
    void onEvent(String eventType, Map<String, Object> data);
}
