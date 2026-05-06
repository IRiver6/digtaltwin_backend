package com.packaging.twin.device;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.AgvTwin;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
public class MqttAgvAdapter implements PackagingDevice, MqttCallback {
    private final String deviceId;
    private final AgvTwin twin;
    private MqttClient client;
    private String brokerUrl;
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MqttAgvAdapter(String deviceId, String brokerUrl) {
        this.deviceId = deviceId;
        this.brokerUrl = brokerUrl;
        this.twin = new AgvTwin();
        initTwin();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("agv");
        twin.getStatus().setOperationalState("idle");
        twin.setTargetNode("PalletizerStation");
        twin.setSpeed(0.5);
        twin.setBatteryLevel(87.3);
        Map<String, Double> pos = new HashMap<>();
        pos.put("x", 45.2);
        pos.put("y", 12.8);
        twin.setPosition(pos);
        twin.setObstacleDistance(2.1);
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
                    String oldState = twin.getStatus().getOperationalState();
                    for (DeviceEventListener listener : listeners) {
                        listener.onStateChanged(oldState, newState);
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

    private void mergeDelta(AgvTwin twin, Map<String, Object> delta) {
        delta.forEach((key, value) -> {
            if (key.equals("sensors")) {
                Map<String, Object> sensors = (Map<String, Object>) value;
                sensors.forEach((sensorName, sensorValue) -> {
                    if ("batteryLevel".equals(sensorName)) {
                        twin.setBatteryLevel(((Number) sensorValue).doubleValue());
                    } else if ("position".equals(sensorName)) {
                        Map<String, Object> pos = (Map<String, Object>) sensorValue;
                        Map<String, Double> newPos = new HashMap<>();
                            newPos.put("x", ((Number) pos.get("x")).doubleValue());
                            newPos.put("y", ((Number) pos.get("y")).doubleValue());
                            twin.setPosition(newPos);
                    } else if ("obstacleDistance".equals(sensorName)) {
                        twin.setObstacleDistance(((Number) sensorValue).doubleValue());
                    } else if ("status".equals(sensorName)) {
                        twin.getStatus().setOperationalState((String) sensorValue);
                    }
                });
            } else if (key.equals("parameters")) {
                Map<String, Object> parameters = (Map<String, Object>) value;
                parameters.forEach((paramName, paramValue) -> {
                    if ("targetNode".equals(paramName)) {
                        twin.setTargetNode((String) paramValue);
                    } else if ("speed".equals(paramName)) {
                        twin.setSpeed(((Number) paramValue).doubleValue());
                    }
                });
            } else if (key.equals("counters")) {
                Map<String, Object> counters = (Map<String, Object>) value;
                if (counters.containsKey("totalProcessed")) {
                    twin.getCounters().setTotalProcessed((Long) counters.get("totalProcessed"));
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
        if ("targetNode".equals(name)) {
            twin.setTargetNode((String) value);
        } else if ("speed".equals(name)) {
            twin.setSpeed(((Number) value).doubleValue());
        }
    }

    @Override
    public void clearCounters(String counterType) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("counterType", counterType);
        sendCommand("clearCounters", params);
        if ("totalProcessed".equals(counterType)) {
            twin.getCounters().setTotalProcessed(0L);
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
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }
}