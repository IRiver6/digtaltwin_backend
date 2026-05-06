package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.mapper.DeviceOeeHourlyMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.entity.DeviceOeeHourly;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
@Api(tags = "生产统计")
public class StatisticsController {

    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    private final DeviceOeeHourlyMapper deviceOeeHourlyMapper;

    @GetMapping("/line/{lineId}/output")
    @ApiOperation(value = "产线产量统计")
    public BaseResponse<Map<String, Object>> getLineOutput(
            @PathVariable String lineId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(1);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        List<DeviceInfo> lineDevices = deviceInfoMapper.selectList(
                new QueryWrapper<DeviceInfo>().eq("line_id", lineId)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("lineId", lineId);
        result.put("startTime", startTime.toString());
        result.put("endTime", endTime.toString());

        long totalOutput = 0;
        long totalPass = 0;
        long totalFail = 0;

        for (DeviceInfo device : lineDevices) {
            List<DeviceOeeHourly> oeeRecords = deviceOeeHourlyMapper.selectList(
                    new QueryWrapper<DeviceOeeHourly>()
                            .eq("device_id", device.getDeviceId())
                            .ge("record_time", startTime)
                            .le("record_time", endTime)
            );

            for (DeviceOeeHourly record : oeeRecords) {
                totalOutput += record.getOutputCount() != null ? record.getOutputCount() : 0;
                totalPass += record.getPassCount() != null ? record.getPassCount() : 0;
                totalFail += record.getFailCount() != null ? record.getFailCount() : 0;
            }
        }

        result.put("totalOutput", totalOutput);
        result.put("totalPass", totalPass);
        result.put("totalFail", totalFail);
        result.put("qualityRate", totalOutput > 0 ? Math.round((double) totalPass / totalOutput * 100 * 10.0) / 10.0 : 0);

        return ResultUtils.success(result);
    }

    @GetMapping("/device/{deviceId}/oee")
    @ApiOperation(value = "设备OEE统计")
    public BaseResponse<Map<String, Object>> getDeviceOee(
            @PathVariable String deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(7);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        List<DeviceOeeHourly> oeeRecords = deviceOeeHourlyMapper.selectList(
                new QueryWrapper<DeviceOeeHourly>()
                        .eq("device_id", deviceId)
                        .ge("record_time", startTime)
                        .le("record_time", endTime)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("deviceId", deviceId);
        result.put("startTime", startTime.toString());
        result.put("endTime", endTime.toString());

        if (!oeeRecords.isEmpty()) {
            double avgOee = oeeRecords.stream()
                    .filter(r -> r.getOeeValue() != null)
                    .mapToDouble(DeviceOeeHourly::getOeeValue)
                    .average()
                    .orElse(0);

            double avgAvailability = oeeRecords.stream()
                    .filter(r -> r.getAvailability() != null)
                    .mapToDouble(DeviceOeeHourly::getAvailability)
                    .average()
                    .orElse(0);

            double avgPerformance = oeeRecords.stream()
                    .filter(r -> r.getPerformance() != null)
                    .mapToDouble(DeviceOeeHourly::getPerformance)
                    .average()
                    .orElse(0);

            double avgQuality = oeeRecords.stream()
                    .filter(r -> r.getQuality() != null)
                    .mapToDouble(DeviceOeeHourly::getQuality)
                    .average()
                    .orElse(0);

            result.put("avgOee", Math.round(avgOee * 10.0) / 10.0);
            result.put("avgAvailability", Math.round(avgAvailability * 10.0) / 10.0);
            result.put("avgPerformance", Math.round(avgPerformance * 10.0) / 10.0);
            result.put("avgQuality", Math.round(avgQuality * 10.0) / 10.0);
            result.put("recordCount", oeeRecords.size());
        } else {
            result.put("avgOee", 0);
            result.put("avgAvailability", 0);
            result.put("avgPerformance", 0);
            result.put("avgQuality", 0);
            result.put("recordCount", 0);
        }

        return ResultUtils.success(result);
    }

    @GetMapping("/device/{deviceId}/utilization")
    @ApiOperation(value = "设备利用率")
    public BaseResponse<Map<String, Object>> getDeviceUtilization(
            @PathVariable String deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(1);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        List<DeviceOeeHourly> oeeRecords = deviceOeeHourlyMapper.selectList(
                new QueryWrapper<DeviceOeeHourly>()
                        .eq("device_id", deviceId)
                        .ge("record_time", startTime)
                        .le("record_time", endTime)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("deviceId", deviceId);
        result.put("startTime", startTime.toString());
        result.put("endTime", endTime.toString());

        long totalRunningTime = 0;
        long totalTime = oeeRecords.size() * 3600;

        for (DeviceOeeHourly record : oeeRecords) {
            if ("running".equals(record.getOperationalState())) {
                totalRunningTime += 3600;
            }
        }

        double utilization = totalTime > 0 ? (double) totalRunningTime / totalTime * 100 : 0;
        result.put("utilization", Math.round(utilization * 10.0) / 10.0);
        result.put("runningTime", totalRunningTime);
        result.put("totalTime", totalTime);

        return ResultUtils.success(result);
    }
}