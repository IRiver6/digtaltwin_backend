package com.packaging.twin.controller;

import com.influxdb.client.InfluxDBClient;
import com.packaging.twin.service.InfluxWriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private InfluxDBClient influxDBClient;

    @Autowired
    private InfluxWriteService influxWriteService;

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            influxDBClient.ping();
            Map<String, Object> result = new HashMap<>();
            result.put("status", "ok");
            result.put("message", "双数据源连接正常");
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", "数据源连接失败: " + e.getMessage());
            return result;
        }
    }

    @GetMapping("/write/test")
    public Map<String, Object> testInfluxWrite() {
        try {
            Instant now = Instant.now();

            influxWriteService.writeSensorData("TEST_DEVICE_001", "temperature", 25.6, now);
            influxWriteService.writeSensorData("TEST_DEVICE_001", "pressure", 101.325, now);

            influxWriteService.writeCounterData("TEST_DEVICE_001", "totalProcessed", 1000L, now);
            influxWriteService.writeCounterData("TEST_DEVICE_001", "goodCount", 995L, now);

            influxWriteService.writeStatusChange("TEST_DEVICE_001", "idle", "running", now);

            influxWriteService.writeParameterChange("TEST_DEVICE_001", "speed", 50, now);
            influxWriteService.writeParameterChange("TEST_DEVICE_001", "mode", "auto", now);

            Map<String, Object> result = new HashMap<>();
            result.put("status", "ok");
            result.put("message", "所有测试数据已写入 InfluxDB");
            return result;
        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", "写入失败: " + e.getMessage());
            return result;
        }
    }
}
