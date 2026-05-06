package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.mapper.AgvMissionMapper;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.model.entity.AgvMission;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AGV控制器
 * 提供AGV设备管理的REST API接口
 */
@RestController
@RequestMapping("/api/v1/agv")
@RequiredArgsConstructor
@Api(tags = "AGV管理")
public class AgvController {

    // AGV任务数据访问层
    private final AgvMissionMapper agvMissionMapper;
    // 设备信息数据访问层
    private final DeviceInfoMapper deviceInfoMapper;
    // 设备当前状态数据访问层
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;

    /**
     * 获取AGV调度列表
     * @return 包含所有AGV设备信息的响应对象
     */
    @GetMapping("/list")
    @ApiOperation(value = "AGV调度列表")
    public BaseResponse<List<Map<String, Object>>> getAgvList() {
        // 查询所有类型为AGV的设备
        List<DeviceInfo> agvDevices = deviceInfoMapper.selectList(
                new QueryWrapper<DeviceInfo>().eq("device_type", "agv")
        );

        // 用于存储最终结果的列表
        List<Map<String, Object>> result = new ArrayList<>();

        // 遍历所有AGV设备，构建返回信息
        for (DeviceInfo device : agvDevices) {
            // 创建单个AGV信息映射
            Map<String, Object> agvInfo = new HashMap<>();
            // 设置设备ID和名称
            agvInfo.put("id", device.getDeviceId());
            agvInfo.put("name", device.getDeviceName());
            // 默认状态为离线
            agvInfo.put("status", "offline");

            // 查询设备当前状态
            DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                    new QueryWrapper<DeviceCurrentStatus>()
                            .eq("device_id", device.getDeviceId())
                            .last("LIMIT 1")
            );

            // 如果状态存在，则更新AGV信息中的状态和传感器数据
            if (status != null) {
                agvInfo.put("status", status.getOperationalState() != null ? status.getOperationalState() : "unknown");
                agvInfo.put("battery", status.getSensorBattery() != null ? status.getSensorBattery() : 100);
                agvInfo.put("speed", status.getSensorSpeed() != null ? status.getSensorSpeed() : 0);
                agvInfo.put("positionX", device.getLocationX() != null ? device.getLocationX() : 0);
                agvInfo.put("positionY", device.getLocationY() != null ? device.getLocationY() : 0);
            }

            // 查询AGV当前执行的任务
            List<AgvMission> missions = agvMissionMapper.selectList(
                    new QueryWrapper<AgvMission>()
                            .eq("agv_id", device.getDeviceId())
                            .eq("status", "executing")
                            .last("LIMIT 1")
            );

            // 如果有正在执行的任务，更新任务信息；否则设置为空闲状态
            if (!missions.isEmpty()) {
                AgvMission mission = missions.get(0);
                agvInfo.put("currentTask", mission.getMissionType());
                agvInfo.put("targetNode", mission.getTargetNode());
            } else {
                agvInfo.put("currentTask", "idle");
                agvInfo.put("targetNode", "-");
            }

            // 将当前AGV信息添加到结果列表中
            result.add(agvInfo);
        }

        // 返回成功响应，包含所有AGV设备信息
        return ResultUtils.success(result);
    }
}