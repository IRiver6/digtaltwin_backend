package com.packaging.twin.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.write.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfluxWriteServiceTest {

    @Mock
    private InfluxDBClient influxDBClient;

    @Mock
    private WriteApiBlocking writeApiBlocking;

    private InfluxWriteService influxWriteService;

    @BeforeEach
    void setUp() {
        when(influxDBClient.getWriteApiBlocking()).thenReturn(writeApiBlocking);
        influxWriteService = new InfluxWriteService(influxDBClient);
    }

    @Test
    void testWriteSensorData() {
        String deviceId = "DEVICE_001";
        String sensorName = "temperature";
        Number value = 25.6;
        Instant time = Instant.now();

        influxWriteService.writeSensorData(deviceId, sensorName, value, time);

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(writeApiBlocking).writePoint(pointCaptor.capture());

        Point capturedPoint = pointCaptor.getValue();
        assertNotNull(capturedPoint);
        assertEquals("sensors", capturedPoint.toLineProtocol().split(",")[0]);
        assertTrue(capturedPoint.toLineProtocol().contains("device_id=DEVICE_001"));
        assertTrue(capturedPoint.toLineProtocol().contains("sensor_name=temperature"));
    }

    @Test
    void testWriteCounterData() {
        String deviceId = "DEVICE_001";
        String counterType = "totalProcessed";
        long value = 1000L;
        Instant time = Instant.now();

        influxWriteService.writeCounterData(deviceId, counterType, value, time);

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(writeApiBlocking).writePoint(pointCaptor.capture());

        Point capturedPoint = pointCaptor.getValue();
        assertNotNull(capturedPoint);
        assertEquals("counters", capturedPoint.toLineProtocol().split(",")[0]);
        assertTrue(capturedPoint.toLineProtocol().contains("device_id=DEVICE_001"));
    }

    @Test
    void testWriteStatusChange() {
        String deviceId = "DEVICE_001";
        String fromState = "idle";
        String toState = "running";
        Instant time = Instant.now();

        influxWriteService.writeStatusChange(deviceId, fromState, toState, time);

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(writeApiBlocking).writePoint(pointCaptor.capture());

        Point capturedPoint = pointCaptor.getValue();
        assertNotNull(capturedPoint);
        assertEquals("status_changes", capturedPoint.toLineProtocol().split(",")[0]);
        assertTrue(capturedPoint.toLineProtocol().contains("device_id=DEVICE_001"));
    }

    @Test
    void testWriteParameterChange() {
        String deviceId = "DEVICE_001";
        String paramName = "speed";
        Object value = 50;
        Instant time = Instant.now();

        influxWriteService.writeParameterChange(deviceId, paramName, value, time);

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(writeApiBlocking).writePoint(pointCaptor.capture());

        Point capturedPoint = pointCaptor.getValue();
        assertNotNull(capturedPoint);
        assertEquals("parameters", capturedPoint.toLineProtocol().split(",")[0]);
        assertTrue(capturedPoint.toLineProtocol().contains("device_id=DEVICE_001"));
        assertTrue(capturedPoint.toLineProtocol().contains("param_name=speed"));
    }

    @Test
    void testWriteStatusChangeNullFromState() {
        String deviceId = "DEVICE_001";
        String fromState = null;
        String toState = "running";
        Instant time = Instant.now();

        influxWriteService.writeStatusChange(deviceId, fromState, toState, time);

        ArgumentCaptor<Point> pointCaptor = ArgumentCaptor.forClass(Point.class);
        verify(writeApiBlocking).writePoint(pointCaptor.capture());

        Point capturedPoint = pointCaptor.getValue();
        assertNotNull(capturedPoint);
        assertTrue(capturedPoint.toLineProtocol().contains("from_state="));
    }
}
