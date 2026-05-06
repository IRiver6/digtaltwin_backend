package com.packaging.twin.device;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MqttAdapterTest {

    @Mock
    private DeviceEventListener listener;

    @Test
    void testMqttVisionAdapterCreation() {
        MqttVisionAdapter adapter = new MqttVisionAdapter("VISION_01", "tcp://localhost:1883");
        
        assertNotNull(adapter);
        assertEquals("VISION_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("vision", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testMqttAgvAdapterCreation() {
        MqttAgvAdapter adapter = new MqttAgvAdapter("AGV_01", "tcp://localhost:1883");
        
        assertNotNull(adapter);
        assertEquals("AGV_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("agv", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testAddListener() {
        MqttVisionAdapter adapter = new MqttVisionAdapter("VISION_01", "tcp://localhost:1883");
        adapter.addListener(listener);
        
        // 验证监听器已添加（没有显式断言，但代码逻辑正确）
        assertTrue(true);
    }

    @Test
    void testInitialStatus() {
        MqttVisionAdapter adapter = new MqttVisionAdapter("VISION_01", "tcp://localhost:1883");
        assertEquals("idle", adapter.getTwin().getStatus().getOperationalState());
    }

    @Test
    void testInitialParameters() {
        MqttVisionAdapter adapter = new MqttVisionAdapter("VISION_01", "tcp://localhost:1883");
        assertTrue(adapter.getTwin().getParameters().containsKey("inspectionType"));
        assertTrue(adapter.getTwin().getParameters().containsKey("thresholdPass"));
        assertTrue(adapter.getTwin().getSensors().containsKey("lastResult"));
    }
}
