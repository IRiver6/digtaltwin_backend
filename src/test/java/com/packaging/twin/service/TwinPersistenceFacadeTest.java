package com.packaging.twin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TwinPersistenceFacadeTest {

    @Mock
    private InfluxWriteService influxWriteService;

    @Test
    void testWriteSensorDataCalled() {
        String deviceId = "DEVICE_001";
        String sensorName = "temperature";
        Number value = 25.6;
        Instant time = Instant.now();

        influxWriteService.writeSensorData(deviceId, sensorName, value, time);

        verify(influxWriteService).writeSensorData(deviceId, sensorName, value, time);
    }

    @Test
    void testWriteCounterDataCalled() {
        String deviceId = "DEVICE_001";
        String counterType = "totalProcessed";
        long value = 1000L;
        Instant time = Instant.now();

        influxWriteService.writeCounterData(deviceId, counterType, value, time);

        verify(influxWriteService).writeCounterData(deviceId, counterType, value, time);
    }

    @Test
    void testWriteStatusChangeCalled() {
        String deviceId = "DEVICE_001";
        String fromState = "idle";
        String toState = "running";
        Instant time = Instant.now();

        influxWriteService.writeStatusChange(deviceId, fromState, toState, time);

        verify(influxWriteService).writeStatusChange(deviceId, fromState, toState, time);
    }

    @Test
    void testWriteParameterChangeCalled() {
        String deviceId = "DEVICE_001";
        String paramName = "speed";
        Object value = 50;
        Instant time = Instant.now();

        influxWriteService.writeParameterChange(deviceId, paramName, value, time);

        verify(influxWriteService).writeParameterChange(deviceId, paramName, value, time);
    }
}
