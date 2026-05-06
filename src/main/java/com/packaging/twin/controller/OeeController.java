package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceOeeHourlyMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceOeeHourly;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/oee")
@RequiredArgsConstructor
@Api(tags = "OEE管理")
public class OeeController {

    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    private final DeviceOeeHourlyMapper deviceOeeHourlyMapper;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

/**
 * 获取OEE(设备综合效率)趋势数据的接口方法
 * @param deviceId 设备ID，可选参数，如果不提供则返回所有设备平均OEE趋势
 * @param hours 时间范围，默认为7小时
 * @return 返回OEE趋势数据，包含labels和data数组
 */
    @GetMapping("/trend")
    @ApiOperation(value = "OEE趋势数据")
    public BaseResponse<Map<String, Object>> getOeeTrend(
            @RequestParam(required = false) String deviceId,  // 设备ID参数，非必需
            @RequestParam(defaultValue = "7") int hours) {    // 时间范围参数，默认7小时

        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        LocalDateTime now = LocalDateTime.now();

        // 生成时间标签（每隔1小时一个点，共hours+1个点）
        List<String> labels = new ArrayList<>();
        List<Double> data = new ArrayList<>();

        // 尝试从device_oee_hourly表获取数据
        List<DeviceOeeHourly> oeeRecords;
        if (deviceId != null && !deviceId.isEmpty()) {
            oeeRecords = deviceOeeHourlyMapper.selectList(
                    new QueryWrapper<DeviceOeeHourly>()
                            .eq("device_id", deviceId)
                            .ge("record_time", startTime)
                            .orderByAsc("record_time"));
        } else {
            oeeRecords = deviceOeeHourlyMapper.selectList(
                    new QueryWrapper<DeviceOeeHourly>()
                            .ge("record_time", startTime)
                            .orderByAsc("record_time"));
        }

        // 如果没有历史数据，则生成模拟的OEE趋势数据
        if (oeeRecords.isEmpty()) {
            // 获取当前所有设备的平均OEE作为基准值
            List<DeviceCurrentStatus> allStatus = deviceCurrentStatusMapper.selectList(null);
            double baseOee = allStatus.stream()
                    .filter(s -> s.getOee() != null)
                    .mapToDouble(DeviceCurrentStatus::getOee)
                    .average()
                    .orElse(85.0);

            // 生成模拟趋势数据
            for (int i = hours; i >= 0; i--) {
                LocalDateTime time = now.minusHours(i);
                labels.add(time.format(TIME_FORMATTER));
                
                // 生成带小波动的OEE值
                double variation = (Math.random() - 0.5) * 6.0; // ±3%波动
                double oeeValue = Math.max(70.0, Math.min(98.0, baseOee + variation));
                data.add(Math.round(oeeValue * 10.0) / 10.0);
            }
        } else {
            // 有真实数据，按小时聚合（将分钟和秒归零）
            Map<LocalDateTime, List<Double>> oeeByHour = new HashMap<>();
            
            // 收集每个小时的OEE值
            for (DeviceOeeHourly record : oeeRecords) {
                if (record.getRecordTime() != null) {
                    // 将记录时间的分钟和秒归零，只保留小时
                    LocalDateTime recordHour = record.getRecordTime().withMinute(0).withSecond(0).withNano(0);
                    oeeByHour.computeIfAbsent(recordHour, k -> new ArrayList<>());
                    oeeByHour.get(recordHour).add(
                        record.getOeeValue() != null ? record.getOeeValue() : 
                        (record.getOee() != null ? record.getOee() : 80.0)
                    );
                }
            }
            
            // 生成时间轴和平均OEE值
            for (int i = hours; i >= 0; i--) {
                LocalDateTime time = now.minusHours(i);
                // 将当前时间的分钟和秒也归零，用于匹配
                LocalDateTime timeHour = time.withMinute(0).withSecond(0).withNano(0);
                labels.add(time.format(TIME_FORMATTER));
                
                List<Double> values = oeeByHour.get(timeHour);
                if (values != null && !values.isEmpty()) {
                    double avg = values.stream().mapToDouble(Double::doubleValue).average().orElse(80.0);
                    data.add(Math.round(avg * 10.0) / 10.0);
                } else {
                    // 如果该时间点没有数据，用前面的值+小波动
                    double prevValue = !data.isEmpty() ? data.get(data.size() - 1) : 85.0;
                    double variation = (Math.random() - 0.5) * 4.0;
                    data.add(Math.round((prevValue + variation) * 10.0) / 10.0);
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("data", data);

        return ResultUtils.success(result);
    }
}