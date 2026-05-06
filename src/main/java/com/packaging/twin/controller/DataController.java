package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.service.InfluxQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 历史数据查询控制器
 * 提供传感器数据、聚合数据、计数器数据和状态变化数据的查询接口
 */
@RestController
@RequestMapping("/api/v1/data")
@RequiredArgsConstructor
@Api(tags = "历史数据查询")
public class DataController {

    /**
     * InfluxDB查询服务
     * 用于执行各种数据查询操作
     */
    private final InfluxQueryService influxQueryService;

    /**
     * 获取传感器历史数据
     * @param deviceId 设备ID，必填参数
     * @param sensorName 传感器名称，可选参数
     * @param startTime 开始时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间前1小时
     * @param endTime 结束时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间
     * @param limit 返回数据条数限制，默认为100
     * @return 传感器历史数据列表
     */
    @GetMapping("/sensors")
    @ApiOperation(value = "传感器历史数据")
    public BaseResponse<List<Map<String, Object>>> getSensorHistory(
            @RequestParam String deviceId,
            @RequestParam(required = false) String sensorName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "100") int limit) {

        // 如果未指定开始时间，默认为当前时间前1小时
        if (startTime == null) {
            startTime = LocalDateTime.now().minusHours(1);
        }
        // 如果未指定结束时间，默认为当前时间
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        // 调用服务查询传感器数据
        List<Map<String, Object>> data = influxQueryService.querySensorData(
                deviceId, sensorName, startTime, endTime, limit
        );

        // 返回查询结果
        return ResultUtils.success(data);
    }

    /**
     * 获取聚合数据
     * @param deviceId 设备ID，必填参数
     * @param sensorName 传感器名称，可选参数
     * @param startTime 开始时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间前1天
     * @param endTime 结束时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间
     * @param aggregation 聚合方式，默认为"avg"
     * @param interval 聚合时间间隔，默认为"1h"
     * @return 聚合数据结果
     */
    @GetMapping("/aggregated")
    @ApiOperation(value = "聚合数据查询")
    public BaseResponse<Map<String, Object>> getAggregatedData(
            @RequestParam String deviceId,
            @RequestParam(required = false) String sensorName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "avg") String aggregation,
            @RequestParam(defaultValue = "1h") String interval) {

        // 如果未指定开始时间，默认为当前时间前1天
        if (startTime == null) {
            startTime = LocalDateTime.now().minusDays(1);
        }
        // 如果未指定结束时间，默认为当前时间
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        // 调用服务查询聚合数据
        Map<String, Object> data = influxQueryService.queryAggregatedData(
                deviceId, sensorName, startTime, endTime, aggregation, interval
        );

        // 返回查询结果
        return ResultUtils.success(data);
    }

    /**
     * 获取计数器历史数据
     * @param deviceId 设备ID，必填参数
     * @param counterType 计数器类型，可选参数
     * @param startTime 开始时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间前1小时
     * @param endTime 结束时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间
     * @param limit 返回数据条数限制，默认为100
     * @return 计数器历史数据列表
     */
    @GetMapping("/counters")
    @ApiOperation(value = "计数器历史查询")
    public BaseResponse<List<Map<String, Object>>> getCounterHistory(
            @RequestParam String deviceId,
            @RequestParam(required = false) String counterType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "100") int limit) {

        // 如果未指定开始时间，默认为当前时间前1小时
        if (startTime == null) {
            startTime = LocalDateTime.now().minusHours(1);
        }
        // 如果未指定结束时间，默认为当前时间
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        // 调用服务查询计数器数据
        List<Map<String, Object>> data = influxQueryService.queryCounterData(
                deviceId, counterType, startTime, endTime, limit
        );

        // 返回查询结果
        return ResultUtils.success(data);
    }

    /**
     * 获取状态变化历史
     * @param deviceId 设备ID，必填参数
     * @param startTime 开始时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间前1小时
     * @param endTime 结束时间，可选参数，格式为"yyyy-MM-dd HH:mm:ss"，默认为当前时间
     * @param limit 返回数据条数限制，默认为100
     * @return 状态变化历史数据列表
     */
    @GetMapping("/status-changes")
    @ApiOperation(value = "状态变化历史")
    public BaseResponse<List<Map<String, Object>>> getStatusChangeHistory(
            @RequestParam String deviceId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "100") int limit) {

        // 如果未指定开始时间，默认为当前时间前1小时
        if (startTime == null) {
            startTime = LocalDateTime.now().minusHours(1);
        }
        // 如果未指定结束时间，默认为当前时间
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        // 调用服务查询状态变化数据
        List<Map<String, Object>> data = influxQueryService.queryStatusChanges(
                deviceId, startTime, endTime, limit
        );

        // 返回查询结果
        return ResultUtils.success(data);
    }
}