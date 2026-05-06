package com.packaging.twin.device;

import java.util.Map;

public class DeviceFactory {
    public static PackagingDevice createDevice(Map<String, Object> config) {
        String type = (String) config.get("type");
        String protocol = (String) config.get("protocol");
        String deviceId = (String) config.get("deviceId");
        
        switch (protocol) {
            case "modbus":
                if ("feeder".equals(type)) {
                    return new ModbusFeederAdapter(deviceId,
                        (String) config.get("host"),
                        (int) config.get("port"),
                        (int) config.get("slaveId"));
                } else if ("weigher".equals(type)) {
                    return new ModbusWeigherAdapter(deviceId,
                        (String) config.get("host"),
                        (int) config.get("port"),
                        (int) config.get("slaveId"));
                } else if ("conveyor".equals(type)) {
                    return new ModbusConveyorAdapter(deviceId,
                        (String) config.get("host"),
                        (int) config.get("port"),
                        (int) config.get("slaveId"));
                } else if ("sealer".equals(type)) {
                    return new ModbusSealerAdapter(deviceId,
                        (String) config.get("host"),
                        (int) config.get("port"),
                        (int) config.get("slaveId"));
                }
                break;
            case "mqtt":
                if ("vision".equals(type)) {
                    return new MqttVisionAdapter(deviceId, (String) config.get("brokerUrl"));
                } else if ("agv".equals(type)) {
                    return new MqttAgvAdapter(deviceId, (String) config.get("brokerUrl"));
                }
                break;
            case "opcua":
                if ("robot".equals(type)) {
                    return new OpcUaRobotAdapter(deviceId, (String) config.get("endpointUrl"));
                } else if ("palletizer".equals(type)) {
                    return new OpcUaPalletizerAdapter(deviceId, (String) config.get("endpointUrl"));
                }
                break;
        }
        throw new IllegalArgumentException("Unsupported type/protocol: " + type + "/" + protocol);
    }
}
