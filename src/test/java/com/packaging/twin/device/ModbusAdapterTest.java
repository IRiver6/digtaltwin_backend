package com.packaging.twin.device;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ModbusAdapterTest {

    @Test
    void testModbusWeigherAdapterCreation() {
        ModbusWeigherAdapter adapter = new ModbusWeigherAdapter("WEIGH_01", "127.0.0.1", 502, 1);
        
        assertNotNull(adapter);
        assertEquals("WEIGH_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("weigher", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testModbusFeederAdapterCreation() {
        ModbusFeederAdapter adapter = new ModbusFeederAdapter("FEED_01", "127.0.0.1", 502, 2);
        
        assertNotNull(adapter);
        assertEquals("FEED_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("feeder", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testModbusConveyorAdapterCreation() {
        ModbusConveyorAdapter adapter = new ModbusConveyorAdapter("CONV_01", "127.0.0.1", 502, 3);
        
        assertNotNull(adapter);
        assertEquals("CONV_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("conveyor", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testModbusSealerAdapterCreation() {
        ModbusSealerAdapter adapter = new ModbusSealerAdapter("SEAL_01", "127.0.0.1", 502, 4);
        
        assertNotNull(adapter);
        assertEquals("SEAL_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("sealer", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testInitialStatus() {
        ModbusWeigherAdapter adapter = new ModbusWeigherAdapter("WEIGH_01", "127.0.0.1", 502, 1);
        assertEquals("idle", adapter.getTwin().getStatus().getOperationalState());
    }

    @Test
    void testInitialParameters() {
        ModbusWeigherAdapter adapter = new ModbusWeigherAdapter("WEIGH_01", "127.0.0.1", 502, 1);
        assertTrue(adapter.getTwin().getParameters().containsKey("targetWeight"));
        assertTrue(adapter.getTwin().getParameters().containsKey("tolerance"));
    }

    @Test
    void testInitialSensors() {
        ModbusWeigherAdapter adapter = new ModbusWeigherAdapter("WEIGH_01", "127.0.0.1", 502, 1);
        assertTrue(adapter.getTwin().getSensors().containsKey("currentWeight"));
    }
}
