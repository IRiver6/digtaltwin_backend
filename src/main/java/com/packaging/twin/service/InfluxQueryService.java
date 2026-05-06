package com.packaging.twin.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.domain.Query;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class InfluxQueryService {

    private final InfluxDBClient influxDBClient;

    public List<Map<String, Object>> querySensorData(String deviceId, String sensorName,
                                                      LocalDateTime startTime, LocalDateTime endTime, int limit) {
        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"db_twin\")\n")
                .append("  |> range(start: ").append(formatTime(startTime)).append(", stop: ").append(formatTime(endTime)).append(")\n")
                .append("  |> filter(fn: (r) => r[\"_measurement\"] == \"sensors\")\n")
                .append("  |> filter(fn: (r) => r[\"device_id\"] == \"").append(deviceId).append("\")\n");
        if (sensorName != null && !sensorName.isEmpty()) {
            flux.append("  |> filter(fn: (r) => r[\"sensor_name\"] == \"").append(sensorName).append("\")\n");
        }
        flux.append("  |> limit(n: ").append(limit).append(")");

        try {
            return executeFluxQuery(flux.toString());
        } catch (Exception e) {
            log.error("Error querying sensor data", e);
            return new ArrayList<>();
        }
    }

    public Map<String, Object> queryAggregatedData(String deviceId, String sensorName,
                                                   LocalDateTime startTime, LocalDateTime endTime,
                                                   String aggregation, String interval) {
        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"db_twin\")\n")
                .append("  |> range(start: ").append(formatTime(startTime)).append(", stop: ").append(formatTime(endTime)).append(")\n")
                .append("  |> filter(fn: (r) => r[\"_measurement\"] == \"sensors\")\n")
                .append("  |> filter(fn: (r) => r[\"device_id\"] == \"").append(deviceId).append("\")\n");
        if (sensorName != null && !sensorName.isEmpty()) {
            flux.append("  |> filter(fn: (r) => r[\"sensor_name\"] == \"").append(sensorName).append("\")\n");
        }
        String aggFn = getAggregationFunction(aggregation);
        flux.append("  |> aggregateWindow(every: ").append(interval).append(", fn: ").append(aggFn).append(")");

        try {
            List<Map<String, Object>> data = executeFluxQuery(flux.toString());

            Map<String, Object> summary = new HashMap<>();
            if (!data.isEmpty()) {
                List<Double> values = data.stream()
                        .filter(m -> m.get("_value") instanceof Number)
                        .map(m -> ((Number) m.get("_value")).doubleValue())
                        .collect(java.util.stream.Collectors.toList());

                if (!values.isEmpty()) {
                    summary.put("count", values.size());
                    summary.put("avg", values.stream().mapToDouble(v -> v).average().orElse(0));
                    summary.put("min", values.stream().mapToDouble(v -> v).min().orElse(0));
                    summary.put("max", values.stream().mapToDouble(v -> v).max().orElse(0));
                    summary.put("sum", values.stream().mapToDouble(v -> v).sum());
                }
            }
            summary.put("data", data);

            return summary;
        } catch (Exception e) {
            log.error("Error querying aggregated data", e);
            return new HashMap<>();
        }
    }

    public List<Map<String, Object>> queryCounterData(String deviceId, String counterType,
                                                      LocalDateTime startTime, LocalDateTime endTime, int limit) {
        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"db_twin\")\n")
                .append("  |> range(start: ").append(formatTime(startTime)).append(", stop: ").append(formatTime(endTime)).append(")\n")
                .append("  |> filter(fn: (r) => r[\"_measurement\"] == \"counters\")\n")
                .append("  |> filter(fn: (r) => r[\"device_id\"] == \"").append(deviceId).append("\")\n");
        if (counterType != null && !counterType.isEmpty()) {
            flux.append("  |> filter(fn: (r) => r[\"counter_type\"] == \"").append(counterType).append("\")\n");
        }
        flux.append("  |> limit(n: ").append(limit).append(")");

        try {
            return executeFluxQuery(flux.toString());
        } catch (Exception e) {
            log.error("Error querying counter data", e);
            return new ArrayList<>();
        }
    }

    public List<Map<String, Object>> queryStatusChanges(String deviceId,
                                                        LocalDateTime startTime, LocalDateTime endTime, int limit) {
        StringBuilder flux = new StringBuilder();
        flux.append("from(bucket: \"db_twin\")\n")
                .append("  |> range(start: ").append(formatTime(startTime)).append(", stop: ").append(formatTime(endTime)).append(")\n")
                .append("  |> filter(fn: (r) => r[\"_measurement\"] == \"status_changes\")\n")
                .append("  |> filter(fn: (r) => r[\"device_id\"] == \"").append(deviceId).append("\")\n")
                .append("  |> limit(n: ").append(limit).append(")");

        try {
            return executeFluxQuery(flux.toString());
        } catch (Exception e) {
            log.error("Error querying status changes", e);
            return new ArrayList<>();
        }
    }

    private List<Map<String, Object>> executeFluxQuery(String fluxQuery) {
        List<Map<String, Object>> results = new ArrayList<>();

        List<FluxTable> tables = influxDBClient.getQueryApi().query(fluxQuery);

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                Map<String, Object> row = new HashMap<>();
                row.put("time", record.getTime() != null ? record.getTime().toString() : "");

                for (Map.Entry<String, Object> entry : record.getValues().entrySet()) {
                    row.put(entry.getKey(), entry.getValue());
                }

                row.put("_measurement", record.getMeasurement());
                results.add(row);
            }
        }

        return results;
    }

    private String getAggregationFunction(String aggregation) {
        switch (aggregation.toLowerCase()) {
            case "avg":
            case "mean":
                return "mean";
            case "sum":
                return "sum";
            case "max":
                return "max";
            case "min":
                return "min";
            case "count":
                return "count";
            default:
                return "mean";
        }
    }

    private String formatTime(LocalDateTime dateTime) {
        return dateTime.atZone(ZoneId.systemDefault()).toInstant().toString();
    }
}
