package com.packaging.twin.device;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeviceFactoryTest {

    @Test
    void testCreateModbusWeigher() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "weigher");
        config.put("protocol", "modbus");
        config.put("deviceId", "WEIGH_01");
        config.put("host", "127.0.0.1");
        config.put("port", 502);
        config.put("slaveId", 1);

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("WEIGH_01", device.getDeviceId());
        assertTrue(device instanceof ModbusWeigherAdapter);
    }

    @Test
    void testCreateModbusFeeder() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "feeder");
        config.put("protocol", "modbus");
        config.put("deviceId", "FEED_01");
        config.put("host", "127.0.0.1");
        config.put("port", 502);
        config.put("slaveId", 2);

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("FEED_01", device.getDeviceId());
        assertTrue(device instanceof ModbusFeederAdapter);
    }

    @Test
    void testCreateModbusConveyor() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "conveyor");
        config.put("protocol", "modbus");
        config.put("deviceId", "CONV_01");
        config.put("host", "127.0.0.1");
        config.put("port", 502);
        config.put("slaveId", 3);

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("CONV_01", device.getDeviceId());
        assertTrue(device instanceof ModbusConveyorAdapter);
    }

    @Test
    void testCreateModbusSealer() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "sealer");
        config.put("protocol", "modbus");
        config.put("deviceId", "SEAL_01");
        config.put("host", "127.0.0.1");
        config.put("port", 502);
        config.put("slaveId", 4);

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("SEAL_01", device.getDeviceId());
        assertTrue(device instanceof ModbusSealerAdapter);
    }

    @Test
    void testCreateMqttVision() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "vision");
        config.put("protocol", "mqtt");
        config.put("deviceId", "VISION_01");
        config.put("brokerUrl", "tcp://localhost:1883");

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("VISION_01", device.getDeviceId());
        assertTrue(device instanceof MqttVisionAdapter);
    }

    @Test
    void testCreateMqttAgv() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "agv");
        config.put("protocol", "mqtt");
        config.put("deviceId", "AGV_01");
        config.put("brokerUrl", "tcp://localhost:1883");

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("AGV_01", device.getDeviceId());
        assertTrue(device instanceof MqttAgvAdapter);
    }

    @Test
    void testCreateOpcUaRobot() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "robot");
        config.put("protocol", "opcua");
        config.put("deviceId", "ROBOT_01");
        config.put("endpointUrl", "opc.tcp://localhost:4840");

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("ROBOT_01", device.getDeviceId());
        assertTrue(device instanceof OpcUaRobotAdapter);
    }

    @Test
    void testCreateOpcUaPalletizer() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "palletizer");
        config.put("protocol", "opcua");
        config.put("deviceId", "PALLETIZER_01");
        config.put("endpointUrl", "opc.tcp://localhost:4840");

        PackagingDevice device = DeviceFactory.createDevice(config);
        assertNotNull(device);
        assertEquals("PALLETIZER_01", device.getDeviceId());
        assertTrue(device instanceof OpcUaPalletizerAdapter);
    }

    @Test
    void testInvalidProtocol() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "weigher");
        config.put("protocol", "invalid_protocol");
        config.put("deviceId", "WEIGH_01");

        assertThrows(IllegalArgumentException.class, () -> {
            DeviceFactory.createDevice(config);
        });
    }

    @Test
    void testInvalidType() {
        Map<String, Object> config = new HashMap<>();
        config.put("type", "invalid_type");
        config.put("protocol", "modbus");
        config.put("deviceId", "TEST_01");
        config.put("host", "127.0.0.1");
        config.put("port", 502);
        config.put("slaveId", 1);

        assertThrows(IllegalArgumentException.class, () -> {
            DeviceFactory.createDevice(config);
        });
    }
}
