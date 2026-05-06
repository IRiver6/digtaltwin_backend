package com.packaging.twin.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BaseDeviceTwinTest {

    @Test
    void testCreation() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        assertNotNull(twin.getIdentity());
        assertNotNull(twin.getStatus());
        assertNotNull(twin.getCounters());
    }

    @Test
    void testSetIdentity() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        BaseDeviceTwin.Identity identity = new BaseDeviceTwin.Identity();
        identity.setDeviceId("WEIGH_01");
        identity.setName("称重设备 1");
        identity.setType("weigher");
        
        twin.setIdentity(identity);
        
        assertEquals("WEIGH_01", twin.getIdentity().getDeviceId());
        assertEquals("称重设备 1", twin.getIdentity().getName());
        assertEquals("weigher", twin.getIdentity().getType());
    }

    @Test
    void testSetStatus() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        BaseDeviceTwin.Status status = new BaseDeviceTwin.Status();
        status.setOperationalState("running");
        status.setControlMode("auto");
        status.setHealthScore(95);
        status.setUptimeSeconds(3600L);
        
        twin.setStatus(status);
        
        assertEquals("running", twin.getStatus().getOperationalState());
        assertEquals("auto", twin.getStatus().getControlMode());
        assertEquals(95, twin.getStatus().getHealthScore());
        assertEquals(3600L, twin.getStatus().getUptimeSeconds());
    }

    @Test
    void testSetCounters() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        BaseDeviceTwin.Counters counters = new BaseDeviceTwin.Counters();
        counters.setTotalProcessed(1000L);
        counters.setBatchCount(5);
        counters.setGoodCount(995);
        counters.setBadCount(5);
        
        twin.setCounters(counters);
        
        assertEquals(1000L, twin.getCounters().getTotalProcessed());
        assertEquals(5, twin.getCounters().getBatchCount());
        assertEquals(995, twin.getCounters().getGoodCount());
        assertEquals(5, twin.getCounters().getBadCount());
    }

    @Test
    void testSetSensorsAndParameters() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        twin.getSensors().put("temperature", 45.5);
        twin.getSensors().put("weight", 500.2);
        twin.getParameters().put("targetWeight", 500.0);
        twin.getParameters().put("speed", 100);
        
        assertEquals(45.5, twin.getSensors().get("temperature"));
        assertEquals(500.2, twin.getSensors().get("weight"));
        assertEquals(500.0, twin.getParameters().get("targetWeight"));
        assertEquals(100, twin.getParameters().get("speed"));
    }

    @Test
    void testSetAlarms() {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        BaseDeviceTwin.Alarm alarm = new BaseDeviceTwin.Alarm();
        alarm.setCode("E101");
        alarm.setMessage("Temperature too high");
        alarm.setSeverity("critical");
        alarm.setTimestamp("2024-05-20T10:00:00");
        
        twin.getAlarms().add(alarm);
        
        assertEquals(1, twin.getAlarms().size());
        assertEquals("E101", twin.getAlarms().get(0).getCode());
    }
}
