package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/devices")
@RequiredArgsConstructor
@Api(tags = "设备管理")
public class DeviceController {

    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    private final DashboardService dashboardService;

    @PostMapping
    @ApiOperation(value = "添加新设备")
    public BaseResponse<Boolean> addDevice(@RequestBody DeviceInfo device) {
        return ResultUtils.success(deviceInfoMapper.insert(device) > 0);
    }

    @PutMapping("/{id}")
    @ApiOperation(value = "更新设备信息")
    public BaseResponse<Boolean> updateDevice(@PathVariable String id, @RequestBody DeviceInfo device) {
        device.setDeviceId(id);
        return ResultUtils.success(deviceInfoMapper.updateById(device) > 0);
    }

    @DeleteMapping("/{id}")
    @ApiOperation(value = "删除设备")
    public BaseResponse<Boolean> deleteDevice(@PathVariable String id) {
        return ResultUtils.success(deviceInfoMapper.deleteById(id) > 0);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "获取设备详情")
    public BaseResponse<DeviceInfo> getDeviceById(@PathVariable String id) {
        DeviceInfo device = deviceInfoMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }
        return ResultUtils.success(device);
    }

    @GetMapping
    @ApiOperation(value = "获取设备列表(分页)")
    public BaseResponse<Page<DeviceInfo>> listDevices(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String deviceType,
            @RequestParam(required = false) String lineId) {

        Page<DeviceInfo> pageParam = new Page<>(page, size);
        QueryWrapper<DeviceInfo> queryWrapper = new QueryWrapper<>();

        if (deviceType != null && !deviceType.isEmpty()) {
            queryWrapper.eq("device_type", deviceType);
        }
        if (lineId != null && !lineId.isEmpty()) {
            queryWrapper.eq("line_id", lineId);
        }

        queryWrapper.orderByDesc("updated_at");
        Page<DeviceInfo> result = deviceInfoMapper.selectPage(pageParam, queryWrapper);
        return ResultUtils.success(result);
    }

    @PutMapping("/{id}/status")
    @ApiOperation(value = "更新设备运行状态")
    public BaseResponse<Boolean> updateDeviceStatus(@PathVariable String id, @RequestBody Map<String, String> statusUpdate) {
        DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                new QueryWrapper<DeviceCurrentStatus>()
                        .eq("device_id", id)
                        .last("LIMIT 1")
        );

        if (status == null) {
            status = new DeviceCurrentStatus();
            status.setDeviceId(id);
            status.setOperationalState(statusUpdate.get("operationalState"));
            return ResultUtils.success(deviceCurrentStatusMapper.insert(status) > 0);
        }

        status.setOperationalState(statusUpdate.get("operationalState"));
        return ResultUtils.success(deviceCurrentStatusMapper.updateById(status) > 0);
    }

    @PutMapping("/{id}/connection")
    @ApiOperation(value = "更新设备连接状态")
    public BaseResponse<Boolean> updateConnectionStatus(@PathVariable String id, @RequestBody Map<String, String> connectionUpdate) {
        DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                new QueryWrapper<DeviceCurrentStatus>()
                        .eq("device_id", id)
                        .last("LIMIT 1")
        );

        if (status == null) {
            status = new DeviceCurrentStatus();
            status.setDeviceId(id);
            status.setConnectionStatus(connectionUpdate.get("connectionStatus"));
            return ResultUtils.success(deviceCurrentStatusMapper.insert(status) > 0);
        }

        status.setConnectionStatus(connectionUpdate.get("connectionStatus"));
        return ResultUtils.success(deviceCurrentStatusMapper.updateById(status) > 0);
    }

    @GetMapping("/efficiency/ranking")
    @ApiOperation(value = "设备效率排行")
    public BaseResponse<List<Map<String, Object>>> getEfficiencyRanking(
            @RequestParam(defaultValue = "5") int topN) {
        return ResultUtils.success(dashboardService.getDeviceEfficiencyRanking(topN));
    }

    @GetMapping("/packaging/status")
    @ApiOperation(value = "包装设备状态")
    public BaseResponse<List<Map<String, Object>>> getPackagingDevicesStatus() {
        List<DeviceInfo> packagingDevices = deviceInfoMapper.selectList(
                new QueryWrapper<DeviceInfo>().eq("device_type", "sealer")
                        .or().eq("device_type", "robot")
                        .or().eq("device_type", "palletizer")
        );

        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (DeviceInfo device : packagingDevices) {
            Map<String, Object> deviceStatus = new java.util.HashMap<>();
            deviceStatus.put("id", device.getDeviceId());
            deviceStatus.put("name", device.getDeviceName());
            deviceStatus.put("type", device.getDeviceType());

            DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                    new QueryWrapper<DeviceCurrentStatus>()
                            .eq("device_id", device.getDeviceId())
                            .last("LIMIT 1")
            );

            if (status != null) {
                deviceStatus.put("status", status.getOperationalState() != null ? status.getOperationalState() : "unknown");
                deviceStatus.put("speed", status.getSensorSpeed());
                deviceStatus.put("oee", status.getOee());
            } else {
                deviceStatus.put("status", "unknown");
            }

            result.add(deviceStatus);
        }

        return ResultUtils.success(result);
    }

    @GetMapping("/{deviceName}/detail")
    @ApiOperation(value = "设备详情(3D Tooltip)")
    public BaseResponse<Map<String, Object>> getDeviceDetail(@PathVariable String deviceName) {
        String normalizedName = deviceName == null ? "" : deviceName.trim();

        DeviceInfo device = deviceInfoMapper.selectOne(
                new QueryWrapper<DeviceInfo>()
                        .eq("device_name", normalizedName)
                        .last("LIMIT 1")
        );

        if (device == null) {
            device = deviceInfoMapper.selectOne(
                    new QueryWrapper<DeviceInfo>()
                            .like("device_name", normalizedName)
                            .or()
                            .like("device_id", normalizedName)
                            .last("LIMIT 1")
            );
        }

        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "设备不存在");
        }

        Map<String, Object> detail = new java.util.HashMap<>();
        detail.put("id", device.getDeviceId());
        detail.put("name", device.getDeviceName());
        detail.put("type", device.getDeviceType());
        detail.put("stationId", device.getStationId());
        detail.put("locationX", device.getLocationX());
        detail.put("locationY", device.getLocationY());
        detail.put("locationZ", device.getLocationZ());
        detail.put("lineId", device.getLineId());
        detail.put("modelPath", device.getModelPath());

        DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                new QueryWrapper<DeviceCurrentStatus>()
                        .eq("device_id", device.getDeviceId())
                        .last("LIMIT 1")
        );

        if (status != null) {
            detail.put("status", status.getOperationalState());
            detail.put("connectionStatus", status.getConnectionStatus());
            detail.put("speed", status.getSensorSpeed());
            detail.put("oee", status.getOee());
            detail.put("output", status.getCounterOutput());
            detail.put("temperature", status.getSensorTemperature());
            detail.put("pressure", status.getSensorPressure());
            detail.put("battery", status.getSensorBattery());
            detail.put("healthScore", status.getHealthScore());
        }

        return ResultUtils.success(detail);
    }
}