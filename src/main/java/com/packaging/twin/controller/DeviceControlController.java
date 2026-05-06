package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.mapper.DeviceParametersMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.entity.DeviceParameters;
import com.packaging.twin.service.WebSocketPushService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 设备远程控制控制器
 * 提供设备的启动、停止、紧急停止、重置和参数修改等功能
 */
@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Api(tags = "设备远程控制")
public class DeviceControlController {

    // 设备信息数据访问层
    private final DeviceInfoMapper deviceInfoMapper;
    // 设备当前状态数据访问层
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    // 设备参数数据访问层
    private final DeviceParametersMapper deviceParametersMapper;
    // WebSocket推送服务
    private final WebSocketPushService webSocketPushService;

    /**
     * 启动设备
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @PostMapping("/{deviceId}/start")
    @ApiOperation(value = "启动设备")
    public BaseResponse<Boolean> startDevice(@PathVariable String deviceId) {
        // 根据设备ID查询设备信息
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        // 获取或创建设备状态
        DeviceCurrentStatus status = getOrCreateStatus(deviceId);
        status.setOperationalState("running");
        status.setConnectionStatus("online");
        deviceCurrentStatusMapper.updateById(status);

        // 构建推送参数并发送WebSocket消息
        Map<String, Object> params = new HashMap<>();
        params.put("message", "设备已启动");
        webSocketPushService.sendDeviceStatus(deviceId, "running", params);

        return ResultUtils.success(true);
    }

    /**
     * 停止设备
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @PostMapping("/{deviceId}/stop")
    @ApiOperation(value = "停止设备")
    public BaseResponse<Boolean> stopDevice(@PathVariable String deviceId) {
        // 根据设备ID查询设备信息
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        // 获取或创建设备状态
        DeviceCurrentStatus status = getOrCreateStatus(deviceId);
        status.setOperationalState("idle");
        deviceCurrentStatusMapper.updateById(status);

        // 构建推送参数并发送WebSocket消息
        Map<String, Object> params2 = new HashMap<>();
        params2.put("message", "设备已停止");
        webSocketPushService.sendDeviceStatus(deviceId, "idle", params2);

        return ResultUtils.success(true);
    }

    /**
     * 紧急停止设备
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @PostMapping("/{deviceId}/emergency-stop")
    @ApiOperation(value = "紧急停止设备")
    public BaseResponse<Boolean> emergencyStopDevice(@PathVariable String deviceId) {
        // 根据设备ID查询设备信息
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        // 获取或创建设备状态
        DeviceCurrentStatus status = getOrCreateStatus(deviceId);
        status.setOperationalState("emergency_stop");
        deviceCurrentStatusMapper.updateById(status);

        // 构建推送参数并发送WebSocket消息
        Map<String, Object> params3 = new HashMap<>();
        params3.put("message", "设备已紧急停止");
        webSocketPushService.sendDeviceStatus(deviceId, "emergency_stop", params3);

        return ResultUtils.success(true);
    }

    /**
     * 重置设备
     * @param deviceId 设备ID
     * @return 操作结果
     */
    @PostMapping("/{deviceId}/reset")
    @ApiOperation(value = "重置设备")
    public BaseResponse<Boolean> resetDevice(@PathVariable String deviceId) {
        // 根据设备ID查询设备信息
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        // 获取或创建设备状态
        DeviceCurrentStatus status = getOrCreateStatus(deviceId);
        status.setOperationalState("idle");
        status.setCounterOutput(0L);
        status.setCounterPass(0L);
        status.setCounterFail(0L);
        deviceCurrentStatusMapper.updateById(status);

        // 构建推送参数并发送WebSocket消息
        Map<String, Object> params4 = new HashMap<>();
        params4.put("message", "设备已重置");
        webSocketPushService.sendDeviceStatus(deviceId, "idle", params4);

        return ResultUtils.success(true);
    }

    /**
     * 修改设备参数
     * @param deviceId 设备ID
     * @param parameters 参数集合
     * @return 操作结果
     */
    @PutMapping("/{deviceId}/parameters")
    @ApiOperation(value = "修改设备参数")
    public BaseResponse<Boolean> updateParameters(
            @PathVariable String deviceId,
            @RequestBody Map<String, Object> parameters) {

        // 根据设备ID查询设备信息
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        // 遍历参数集合，更新或创建设备参数
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            String paramName = entry.getKey();
            Object paramValue = entry.getValue();

            // 查询是否存在该参数
            DeviceParameters existingParam = deviceParametersMapper.selectOne(
                    new QueryWrapper<DeviceParameters>()
                            .eq("device_id", deviceId)
                            .eq("param_name", paramName)
                            .last("LIMIT 1")
            );

            if (existingParam != null) {
                // 更新现有参数
                existingParam.setParamValue(paramValue != null ? paramValue.toString() : "");
                existingParam.setUpdateTime(LocalDateTime.now());
                deviceParametersMapper.updateById(existingParam);
            } else {
                // 创建新参数
                DeviceParameters newParam = new DeviceParameters();
                newParam.setDeviceId(deviceId);
                newParam.setParamName(paramName);
                newParam.setParamValue(paramValue != null ? paramValue.toString() : "");
                newParam.setUpdateTime(LocalDateTime.now());
                deviceParametersMapper.insert(newParam);
            }
        }

        return ResultUtils.success(true);
    }

    /**
     * 获取或创建设备状态
     * @param deviceId 设备ID
     * @return 设备当前状态
     */
    private DeviceCurrentStatus getOrCreateStatus(String deviceId) {
        // 查询设备当前状态
        DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                new QueryWrapper<DeviceCurrentStatus>()
                        .eq("device_id", deviceId)
                        .last("LIMIT 1")
        );

        // 如果状态不存在，则创建新状态
        if (status == null) {
            status = new DeviceCurrentStatus();
            status.setDeviceId(deviceId);
            status.setConnectionStatus("online");
            deviceCurrentStatusMapper.insert(status);
        }

        return status;
    }
}