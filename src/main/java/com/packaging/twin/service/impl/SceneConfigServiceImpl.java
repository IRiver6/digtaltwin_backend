package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.packaging.twin.controller.SceneConfigController;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.service.DeviceCurrentStatusService;
import com.packaging.twin.service.DeviceInfoService;
import com.packaging.twin.service.SceneConfigService;
import com.packaging.twin.service.SimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场景配置服务实现类
 * 实现了场景配置的获取功能，支持真实环境和模拟环境
 */
@Service
@RequiredArgsConstructor
public class SceneConfigServiceImpl implements SceneConfigService {

    // 注入设备信息服务
    private final DeviceInfoService deviceInfoService;
    // 注入设备当前状态服务
    private final DeviceCurrentStatusService deviceCurrentStatusService;
    // 注入模拟服务
    private final SimulationService simulationService;

    /**
     * 获取场景配置
     * @param isSimulator 是否为模拟环境
     * @return 场景配置对象
     */
    @Override
    public SceneConfigController.SceneConfig getSceneConfig(boolean isSimulator) {
        // 创建场景配置对象
        SceneConfigController.SceneConfig config = new SceneConfigController.SceneConfig();
        // 设置模式（模拟器或真实）
        config.setMode(isSimulator ? "simulator" : "real");

        // 获取场景中所有设备信息，按产线和坐标排序
        List<DeviceInfo> deviceInfoList = deviceInfoService.list(
                new LambdaQueryWrapper<DeviceInfo>()
                        .orderByAsc(DeviceInfo::getLineId)
                        .orderByAsc(DeviceInfo::getLocationY)
                        .orderByAsc(DeviceInfo::getLocationX)
        );

        // 创建设备状态映射表
        Map<String, DeviceCurrentStatus> statusMap = new HashMap<>();
        // 创建设备ID列表
        List<String> deviceIds = new ArrayList<>();
        for (DeviceInfo device : deviceInfoList) {
            deviceIds.add(device.getDeviceId());
        }

        // 如果设备ID列表不为空，获取所有设备的当前状态
        if (!deviceIds.isEmpty()) {
            List<DeviceCurrentStatus> statusList = deviceCurrentStatusService.list(
                    new LambdaQueryWrapper<DeviceCurrentStatus>()
                            .in(DeviceCurrentStatus::getDeviceId, deviceIds)
            );
            // 将状态信息存入映射表
            for (DeviceCurrentStatus status : statusList) {
                statusMap.put(status.getDeviceId(), status);
            }
        }

        // 创建各种设备的配置列表
        List<SceneConfigController.RobotArmConfig> robotArms = new ArrayList<>();
        List<SceneConfigController.AGVConfig> agvs = new ArrayList<>();
        List<SceneConfigController.ConveyorConfig> conveyors = new ArrayList<>();
        List<SceneConfigController.DeviceConfig> devices = new ArrayList<>();
        List<SceneConfigController.SceneItemConfig> items = new ArrayList<>();

        // 遍历所有设备，根据设备类型创建对应的配置
        for (DeviceInfo device : deviceInfoList) {
            // 获取设备状态
            DeviceCurrentStatus status = statusMap.get(device.getDeviceId());
            // 获取设备类型
            String deviceType = device.getDeviceType();

            // 计算设备坐标（除以10转换为米）
            double x = (device.getLocationX() != null ? device.getLocationX() : 0) / 1.0;
            double z = (device.getLocationZ() != null ? device.getLocationZ() : 0) / 1.0;
            // 设置设备运行状态，默认为空闲
            String operationalState = "idle";
            if (status != null && status.getOperationalState() != null) {
                operationalState = status.getOperationalState();
            }

            // 根据设备类型创建不同的配置
            SceneConfigController.SceneItemConfig item = new SceneConfigController.SceneItemConfig();
            item.setId(device.getDeviceId());
            item.setName(device.getDeviceName());
            item.setX(x);
            item.setZ(z);
            item.setStatus(operationalState);
            item.setModelPath(device.getModelPath());

            if ("robot".equals(deviceType)) {
                // 机器人配置
                String task = getRobotTask(device.getDeviceName());
                int efficiency = 95;
                int speed = 75;
                if (status != null) {
                    if (status.getHealthScore() != null) {
                        efficiency = status.getHealthScore().intValue();
                    }
                    if (status.getSensorSpeed() != null) {
                        speed = status.getSensorSpeed().intValue();
                    }
                }
                // 根据任务设置机器人朝向
                double rotation = (task.equals("贴标") || task.equals("上料")) ? 0 : Math.PI;
                item.setCategory("robot");
                item.setType("robot");
                item.setRotation(rotation);
                item.setTask(task);
                item.setEfficiency(efficiency);
                item.setSpeed(speed);
                robotArms.add(new SceneConfigController.RobotArmConfig(
                        device.getDeviceId(),
                        device.getDeviceName(),
                        x, z,
                        rotation,
                        operationalState,
                        task,
                        efficiency,
                        speed
                ));
            } else if ("agv".equals(deviceType)) {
                // AGV配置
                int battery = 80;
                if (status != null && status.getSensorBattery() != null) {
                    battery = status.getSensorBattery().intValue();
                }
                String task = getAgvTask(operationalState, battery);
                int load = "running".equals(operationalState) ? 150 : 0;
                String destination = getAgvDestination(device.getDeviceId());
                item.setCategory("agv");
                item.setType("agv");
                item.setBattery(battery);
                item.setTask(task);
                item.setLoad(load);
                item.setDestination(destination);
                agvs.add(new SceneConfigController.AGVConfig(
                        device.getDeviceId(),
                        device.getDeviceName(),
                        x, z,
                        operationalState,
                        battery,
                        task,
                        load,
                        destination
                ));
            } else if ("conveyor".equals(deviceType)) {
                // 传送带配置
                int speed = 40;
                if (status != null && status.getSensorSpeed() != null) {
                    speed = status.getSensorSpeed().intValue();
                }
                String conveyorName = device.getDeviceName();
                item.setCategory("conveyor");
                item.setType("conveyor");
                item.setSpeed(speed);
                conveyors.add(new SceneConfigController.ConveyorConfig(
                        device.getDeviceId(),
                        conveyorName,
                        x, z,
                        100,
                        "#ff9500",
                        speed,
                        operationalState
                ));
            } else if ("wrapper".equals(deviceType)) {
                // 包装机配置
                int speed = 25;
                int efficiency = 95;
                if (status != null) {
                    if (status.getSensorSpeed() != null) {
                        speed = status.getSensorSpeed().intValue();
                    }
                    if (status.getHealthScore() != null) {
                        efficiency = status.getHealthScore().intValue();
                    }
                }
                item.setCategory("machine");
                item.setType("wrapping");
                item.setSpeed(speed);
                item.setEfficiency(efficiency);
                devices.add(new SceneConfigController.DeviceConfig(
                        device.getDeviceId(),
                        device.getDeviceName(),
                        "wrapping",
                        x, z,
                        operationalState,
                        speed,
                        efficiency
                ));
            } else {
                // 其他设备配置
                String type = mapDeviceType(deviceType);
                int speed = 0;
                int efficiency = 95;
                if (status != null) {
                    if (status.getSensorSpeed() != null) {
                        speed = status.getSensorSpeed().intValue();
                    }
                    if (status.getHealthScore() != null) {
                        efficiency = status.getHealthScore().intValue();
                    }
                }
                item.setCategory("machine");
                item.setType(type);
                item.setSpeed(speed);
                item.setEfficiency(efficiency);
                devices.add(new SceneConfigController.DeviceConfig(
                        device.getDeviceId(),
                        device.getDeviceName(),
                        type,
                        x, z,
                        operationalState,
                        speed,
                        efficiency
                ));
            }
            items.add(item);
        }

        // 如果是模拟环境，应用模拟数据
        if (isSimulator) {
            applySimulatorData(agvs, conveyors, robotArms);
        }

        // 设置各类设备配置到场景配置中
        config.setItems(items);
        config.setRobotArms(robotArms);
        config.setAgvs(agvs);
        config.setConveyors(conveyors);
        config.setDevices(devices);

        return config;
    }

    /**
     * 获取机器人任务类型
     * 工艺顺序：上料 → 贴标 → 分拣 → 装箱
     * 机械臂01，05：上料
     * 机械臂02，06：贴标
     * 机械臂03，07：分拣
     * 机械臂04，08：装箱
     * @param deviceName 设备名称
     * @return 任务类型
     */
    private String getRobotTask(String deviceName) {
        if (deviceName.contains("贴标")) return "贴标";
        if (deviceName.contains("分拣")) return "分拣";
        if (deviceName.contains("码垛")) return "码垛";
        if (deviceName.contains("装箱")) return "装箱";
        if (deviceName.contains("上料")) return "上料";
        if (deviceName.contains("01") || deviceName.contains("05")) return "上料";
        if (deviceName.contains("02") || deviceName.contains("06")) return "贴标";
        if (deviceName.contains("03") || deviceName.contains("07")) return "分拣";
        if (deviceName.contains("04") || deviceName.contains("08")) return "装箱";
        return "操作";
    }

    /**
     * 获取AGV任务类型
     * @param status 运行状态
     * @param battery 电量
     * @return 任务类型
     */
    private String getAgvTask(String status, int battery) {
        if (battery < 20) return "充电";
        if ("idle".equals(status)) return "待命";
        if ("warning".equals(status)) return "告警";
        if ("charging".equals(status)) return "充电";
        return "搬运";
    }

    /**
     * 获取AGV目的地
     * @param deviceId 设备ID
     * @return 目的地
     */
    private String getAgvDestination(String deviceId) {
        if (deviceId.contains("01")) return "原料区→封箱区";
        if (deviceId.contains("02")) return "封箱区→码垛区";
        if (deviceId.contains("03")) return "码垛区→出港区";
        if (deviceId.contains("04")) return "原料区→检测区";
        if (deviceId.contains("05")) return "充电站";
        return "待命点";
    }

    /**
     * 映射设备类型
     * @param deviceType 设备类型
     * @return 映射后的类型
     */
    private String mapDeviceType(String deviceType) {
        if ("feeder".equals(deviceType)) return "control";
        if ("weigher".equals(deviceType)) return "weighing";
        if ("vision".equals(deviceType)) return "vision";
        if ("sealer".equals(deviceType)) return "sealing";
        if ("palletizer".equals(deviceType)) return "palletizer";
        return "control";
    }

    /**
     * 应用模拟数据
     * @param agvs AGV配置列表
     * @param conveyors 传送带配置列表
     * @param robotArms 机器人配置列表
     */
    private void applySimulatorData(
            List<SceneConfigController.AGVConfig> agvs,
            List<SceneConfigController.ConveyorConfig> conveyors,
            List<SceneConfigController.RobotArmConfig> robotArms) {

        // 获取模拟统计数据
        Map<String, Object> simStats = simulationService.getSimulationStats();
        String simStatus = simStats != null ? (String) simStats.get("status") : "running";

        // 更新AGV数据
        for (SceneConfigController.AGVConfig agv : agvs) {
            // 随机改变电量
            double batteryChange = (Math.random() - 0.5) * 5;
            int newBattery = (int) Math.max(10, Math.min(100, agv.getBattery() + batteryChange));
            agv.setBattery(newBattery);

            // 根据电量更新AGV状态
            if (newBattery < 20) {
                agv.setStatus("charging");
                agv.setTask("充电");
                agv.setDestination("充电站");
            } else if ("running".equals(simStatus)) {
                agv.setStatus("running");
                if (agv.getTask() == null || "待命".equals(agv.getTask()) || "充电".equals(agv.getTask())) {
                    agv.setTask("搬运");
                }
            }
        }

        // 更新传送带数据
        for (SceneConfigController.ConveyorConfig conveyor : conveyors) {
            if ("running".equals(simStatus)) {
                // 随机改变速度
                int speedVar = (int) (Math.random() * 10 - 3);
                conveyor.setSpeed(Math.max(20, Math.min(60, conveyor.getSpeed() + speedVar)));
            }
        }

        // 更新机器人数据
        for (SceneConfigController.RobotArmConfig robot : robotArms) {
            if ("running".equals(simStatus)) {
                // 随机改变效率
                int effVar = (int) (Math.random() * 4 - 2);
                robot.setEfficiency(Math.max(85, Math.min(99, robot.getEfficiency() + effVar)));
            }
        }
    }
}
