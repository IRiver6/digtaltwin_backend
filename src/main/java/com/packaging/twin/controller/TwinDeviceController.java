package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.service.TwinDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/twin/devices")
public class TwinDeviceController {

    @Autowired
    private TwinDeviceService twinDeviceService;

    @PostMapping
    public BaseResponse<String> registerDevice(@RequestBody DeviceInfo deviceInfo, @RequestParam String protocol) {
        String deviceId = twinDeviceService.registerDevice(deviceInfo, protocol);
        return ResultUtils.success(deviceId);
    }

    @GetMapping("/{deviceId}")
    public BaseResponse<BaseDeviceTwin> getDeviceTwin(@PathVariable String deviceId) {
        BaseDeviceTwin twin = twinDeviceService.getDeviceTwin(deviceId);
        return ResultUtils.success(twin);
    }

    @PutMapping("/{deviceId}/status")
    public BaseResponse<Boolean> updateDeviceStatus(@PathVariable String deviceId, @RequestBody BaseDeviceTwin.Status status) {
        twinDeviceService.updateDeviceStatus(deviceId, status);
        return ResultUtils.success(true);
    }

    @PutMapping("/{deviceId}/parameters")
    public BaseResponse<Boolean> updateDeviceParameters(@PathVariable String deviceId, @RequestBody Map<String, Object> params) {
        twinDeviceService.updateDeviceParameters(deviceId, params);
        return ResultUtils.success(true);
    }

    @PostMapping("/{deviceId}/sync")
    public BaseResponse<Boolean> syncDeviceTwin(@PathVariable String deviceId, @RequestBody BaseDeviceTwin twin, @RequestParam String protocol) {
        twinDeviceService.syncDeviceTwin(deviceId, twin, protocol);
        return ResultUtils.success(true);
    }

    @PostMapping("/{deviceId}/alarm")
    public BaseResponse<Boolean> handleDeviceAlarm(@PathVariable String deviceId, @RequestBody BaseDeviceTwin.Alarm alarm) {
        twinDeviceService.handleDeviceAlarm(deviceId, alarm);
        return ResultUtils.success(true);
    }

    @PostMapping("/{deviceId}/connect")
    public BaseResponse<Boolean> connectDevice(@PathVariable String deviceId, @RequestBody Map<String, Object> config) {
        Object connection = twinDeviceService.createDeviceConnection(deviceId, config);
        return ResultUtils.success(connection != null);
    }

    @DeleteMapping("/{deviceId}/connect")
    public BaseResponse<Boolean> disconnectDevice(@PathVariable String deviceId) {
        twinDeviceService.disconnectDevice(deviceId);
        return ResultUtils.success(true);
    }
}
