package com.packaging.twin.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class InfluxWriteService {

    private final InfluxDBClient influxDBClient;

    public void writeSensorData(String deviceId, String sensorName, Number value, Instant time) {
        Point point = Point.measurement("sensors")
                .addTag("device_id", deviceId)
                .addTag("sensor_name", sensorName)
                .addField("value", value.doubleValue())
                .time(time, WritePrecision.NS);
        writePoint(point);
    }

    public void writeCounterData(String deviceId, String counterType, long value, Instant time) {
        Point point = Point.measurement("counters")
                .addTag("device_id", deviceId)
                .addTag("counter_type", counterType)
                .addField("value", value)
                .time(time, WritePrecision.NS);
        writePoint(point);
    }

    public void writeStatusChange(String deviceId, String fromState, String toState, Instant time) {
        Point point = Point.measurement("status_changes")
                .addTag("device_id", deviceId)
                .addField("operational_state", toState)
                .addField("from_state", fromState != null ? fromState : "")
                .addField("to_state", toState)
                .time(time, WritePrecision.NS);
        writePoint(point);
    }

    public void writeParameterChange(String deviceId, String paramName, Object value, Instant time) {
        Point point = Point.measurement("parameters")
                .addTag("device_id", deviceId)
                .addTag("param_name", paramName)
                .addField("value", value != null ? value.toString() : "")
                .time(time, WritePrecision.NS);
        writePoint(point);
    }

    private void writePoint(Point point) {
        WriteApiBlocking writeApi = influxDBClient.getWriteApiBlocking();
        writeApi.writePoint(point);
    }
}
