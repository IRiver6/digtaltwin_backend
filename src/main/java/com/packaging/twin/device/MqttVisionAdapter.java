package com.packaging.twin.device;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.VisionTwin;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class MqttVisionAdapter implements PackagingDevice, MqttCallback {
    private final String deviceId;
    private final VisionTwin twin;
    private MqttClient client;
    private String brokerUrl;
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MqttVisionAdapter(String deviceId, String brokerUrl) {
        this.deviceId = deviceId;
        this.brokerUrl = brokerUrl;
        this.twin = new VisionTwin();
        initTwin();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("vision");
        twin.getStatus().setOperationalState("idle");
        twin.setInspectionType("label_quality");
        twin.setThresholdPass(0.95);
        twin.setExposureTime(50);
        twin.setIlluminationLevel(80);
        twin.setLastResult("pass");
        twin.setDefectCode("none");
        twin.setConfidence(0.98);
        twin.getParameters().put("inspectionType", "label_quality");
        twin.getParameters().put("thresholdPass", 0.95);
        twin.getParameters().put("exposureTime", 50);
        twin.getParameters().put("illuminationLevel", 80);
        twin.getSensors().put("lastResult", "pass");
        twin.getSensors().put("defectCode", "none");
        twin.getSensors().put("confidence", 0.98);
    }

    @Override
    public void connect() throws Exception {
        client = new MqttClient(brokerUrl, deviceId + "_adapter", new MemoryPersistence());
        client.setCallback(this);
        client.connect();
        client.subscribe("/twin/device/" + deviceId + "/update");
        client.subscribe("/twin/device/" + deviceId + "/event");
        client.subscribe("/twin/device/" + deviceId + "/command/response");
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String payload = new String(message.getPayload());
        if (topic.endsWith("/update")) {
            Map<String, Object> delta = objectMapper.readValue(payload, new TypeReference<Map<String, Object>>() {});
            mergeDelta(twin, delta);
            if (delta.containsKey("status") && delta.get("status") instanceof Map) {
                Map<String, Object> statusMap = (Map<String, Object>) delta.get("status");
                String newState = (String) statusMap.get("operationalState");
                if (newState != null) {
                    for (DeviceEventListener listener : listeners) {
                        listener.onStateChanged(twin.getStatus().getOperationalState(), newState);
                    }
                    twin.getStatus().setOperationalState(newState);
                }
            }
        } else if (topic.endsWith("/event")) {
            Map<String, Object> event = objectMapper.readValue(payload, new TypeReference<Map<String, Object>>() {});
            String eventType = (String) event.get("eventType");
            Map<String, Object> data = (Map<String, Object>) event.get("data");
            for (DeviceEventListener listener : listeners) {
                listener.onEvent(eventType, data);
            }
        }
    }

    private void mergeDelta(VisionTwin twin, Map<String, Object> delta) {
        delta.forEach((key, value) -> {
            if (key.equals("sensors")) {
                Map<String, Object> sensors = (Map<String, Object>) value;
                sensors.forEach((sensorName, sensorValue) -> {
                    if ("lastResult".equals(sensorName)) {
                        twin.setLastResult((String) sensorValue);
                        twin.getSensors().put("lastResult", sensorValue);
                    } else if ("defectCode".equals(sensorName)) {
                        twin.setDefectCode((String) sensorValue);
                        twin.getSensors().put("defectCode", sensorValue);
                    } else if ("confidence".equals(sensorName)) {
                        twin.setConfidence(((Number) sensorValue).doubleValue());
                        twin.getSensors().put("confidence", sensorValue);
                    }
                });
            } else if (key.equals("parameters")) {
                Map<String, Object> parameters = (Map<String, Object>) value;
                parameters.forEach((paramName, paramValue) -> {
                    if ("inspectionType".equals(paramName)) {
                        twin.setInspectionType((String) paramValue);
                        twin.getParameters().put("inspectionType", paramValue);
                    } else if ("thresholdPass".equals(paramName)) {
                        twin.setThresholdPass(((Number) paramValue).doubleValue());
                        twin.getParameters().put("thresholdPass", paramValue);
                    } else if ("exposureTime".equals(paramName)) {
                        twin.setExposureTime((Integer) paramValue);
                        twin.getParameters().put("exposureTime", paramValue);
                    } else if ("illuminationLevel".equals(paramName)) {
                        twin.setIlluminationLevel((Integer) paramValue);
                        twin.getParameters().put("illuminationLevel", paramValue);
                    }
                });
            } else if (key.equals("counters")) {
                Map<String, Object> counters = (Map<String, Object>) value;
                if (counters.containsKey("totalProcessed")) {
                    twin.getCounters().setTotalProcessed((Long) counters.get("totalProcessed"));
                }
                if (counters.containsKey("batchCount")) {
                    twin.getCounters().setBatchCount((Integer) counters.get("batchCount"));
                }
                if (counters.containsKey("goodCount")) {
                    twin.getCounters().setGoodCount((Integer) counters.get("goodCount"));
                }
                if (counters.containsKey("badCount")) {
                    twin.getCounters().setBadCount((Integer) counters.get("badCount"));
                }
            }
        });
    }

    private void sendCommand(String command, Map<String, Object> params) throws Exception {
        String topic = "/twin/device/" + deviceId + "/command";
        Map<String, Object> cmd = new HashMap<>();
        cmd.put("command", command);
        cmd.put("requestId", UUID.randomUUID().toString());
        if (params != null) cmd.put("params", params);
        String payload = objectMapper.writeValueAsString(cmd);
        MqttMessage message = new MqttMessage(payload.getBytes());
        message.setQos(1);
        client.publish(topic, message);
    }

    @Override
    public void start() throws Exception {
        sendCommand("start", null);
        twin.getStatus().setOperationalState("running");
    }

    @Override
    public void stop() throws Exception {
        sendCommand("stop", null);
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void emergencyStop() throws Exception {
        sendCommand("emergencyStop", null);
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void reset() throws Exception {
        sendCommand("reset", null);
        twin.getStatus().setOperationalState("idle");
    }

    @Override
    public void setParameter(String name, Object value) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("paramName", name);
        params.put("value", value);
        sendCommand("setParameter", params);
        if ("inspectionType".equals(name)) {
            twin.setInspectionType((String) value);
            twin.getParameters().put("inspectionType", value);
        } else if ("thresholdPass".equals(name)) {
            twin.setThresholdPass(((Number) value).doubleValue());
            twin.getParameters().put("thresholdPass", value);
        } else if ("exposureTime".equals(name)) {
            twin.setExposureTime((Integer) value);
            twin.getParameters().put("exposureTime", value);
        } else if ("illuminationLevel".equals(name)) {
            twin.setIlluminationLevel((Integer) value);
            twin.getParameters().put("illuminationLevel", value);
        }
    }

    @Override
    public void clearCounters(String counterType) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("counterType", counterType);
        sendCommand("clearCounters", params);
        if ("totalProcessed".equals(counterType)) {
            twin.getCounters().setTotalProcessed(0L);
        } else if ("batchCount".equals(counterType)) {
            twin.getCounters().setBatchCount(0);
        } else if ("goodCount".equals(counterType)) {
            twin.getCounters().setGoodCount(0);
        } else if ("badCount".equals(counterType)) {
            twin.getCounters().setBadCount(0);
        }
    }

    @Override
    public void addListener(DeviceEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public BaseDeviceTwin getTwin() {
        return twin;
    }

    @Override
    public void disconnect() throws Exception {
        if (client != null && client.isConnected()) {
            client.disconnect();
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.error("Connection lost: {}", cause.getMessage());
        log.error("MQTT Connection lost! Reason: ", cause);
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }
}