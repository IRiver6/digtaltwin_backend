package com.packaging.twin.device;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpcUaAdapterTest {

    @Test
    void testOpcUaRobotAdapterCreation() {
        OpcUaRobotAdapter adapter = new OpcUaRobotAdapter("ROBOT_01", "opc.tcp://localhost:4840");
        
        assertNotNull(adapter);
        assertEquals("ROBOT_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("robot", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testOpcUaPalletizerAdapterCreation() {
        OpcUaPalletizerAdapter adapter = new OpcUaPalletizerAdapter("PALLETIZER_01", "opc.tcp://localhost:4840");
        
        assertNotNull(adapter);
        assertEquals("PALLETIZER_01", adapter.getDeviceId());
        assertNotNull(adapter.getTwin());
        assertEquals("palletizer", adapter.getTwin().getIdentity().getType());
    }

    @Test
    void testInitialStatus() {
        OpcUaRobotAdapter adapter = new OpcUaRobotAdapter("ROBOT_01", "opc.tcp://localhost:4840");
        assertEquals("idle", adapter.getTwin().getStatus().getOperationalState());
    }

    @Test
    void testInitialParameters() {
        OpcUaRobotAdapter adapter = new OpcUaRobotAdapter("ROBOT_01", "opc.tcp://localhost:4840");
        assertTrue(adapter.getTwin().getParameters().containsKey("pickPosition"));
        assertTrue(adapter.getTwin().getParameters().containsKey("placePosition"));
    }

    @Test
    void testInitialCounters() {
        OpcUaRobotAdapter adapter = new OpcUaRobotAdapter("ROBOT_01", "opc.tcp://localhost:4840");
        assertNotNull(adapter.getTwin().getCounters());
    }
}
