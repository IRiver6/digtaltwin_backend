package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.service.SceneConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/scene")
@RequiredArgsConstructor
public class SceneConfigController {

    private final SceneConfigService sceneConfigService;

    @GetMapping("/config")
    public BaseResponse<SceneConfig> getSceneConfig(@RequestParam(defaultValue = "real") String mode) {
        boolean isSimulator = "simulator".equals(mode);
        return ResultUtils.success(sceneConfigService.getSceneConfig(isSimulator));
    }

    public static class SceneConfig {
        private String mode;
        private List<SceneItemConfig> items;
        private List<RobotArmConfig> robotArms;
        private List<AGVConfig> agvs;
        private List<ConveyorConfig> conveyors;
        private List<DeviceConfig> devices;

        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
        public List<SceneItemConfig> getItems() { return items; }
        public void setItems(List<SceneItemConfig> items) { this.items = items; }
        public List<RobotArmConfig> getRobotArms() { return robotArms; }
        public void setRobotArms(List<RobotArmConfig> robotArms) { this.robotArms = robotArms; }
        public List<AGVConfig> getAgvs() { return agvs; }
        public void setAgvs(List<AGVConfig> agvs) { this.agvs = agvs; }
        public List<ConveyorConfig> getConveyors() { return conveyors; }
        public void setConveyors(List<ConveyorConfig> conveyors) { this.conveyors = conveyors; }
        public List<DeviceConfig> getDevices() { return devices; }
        public void setDevices(List<DeviceConfig> devices) { this.devices = devices; }
    }

    public static class SceneItemConfig {
        private String id;
        private String name;
        private String category;
        private String type;
        private double x;
        private double z;
        private double rotation;
        private String status;
        private String task;
        private Integer battery;
        private Integer speed;
        private Integer efficiency;
        private Integer load;
        private String destination;
        private String modelPath;

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getZ() { return z; }
        public void setZ(double z) { this.z = z; }
        public double getRotation() { return rotation; }
        public void setRotation(double rotation) { this.rotation = rotation; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTask() { return task; }
        public void setTask(String task) { this.task = task; }
        public Integer getBattery() { return battery; }
        public void setBattery(Integer battery) { this.battery = battery; }
        public Integer getSpeed() { return speed; }
        public void setSpeed(Integer speed) { this.speed = speed; }
        public Integer getEfficiency() { return efficiency; }
        public void setEfficiency(Integer efficiency) { this.efficiency = efficiency; }
        public Integer getLoad() { return load; }
        public void setLoad(Integer load) { this.load = load; }
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }

        public String getModelPath() {
            return modelPath;
        }

        public void setModelPath(String modelPath) {
            this.modelPath = modelPath;
        }
    }

    public static class RobotArmConfig {
        private String id;
        private String name;
        private double x;
        private double z;
        private double rotation;
        private String status;
        private String task;
        private int efficiency;
        private int speed;

        public RobotArmConfig(String id, String name, double x, double z, double rotation, String status, String task, int efficiency, int speed) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.z = z;
            this.rotation = rotation;
            this.status = status;
            this.task = task;
            this.efficiency = efficiency;
            this.speed = speed;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getZ() { return z; }
        public void setZ(double z) { this.z = z; }
        public double getRotation() { return rotation; }
        public void setRotation(double rotation) { this.rotation = rotation; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getTask() { return task; }
        public void setTask(String task) { this.task = task; }
        public int getEfficiency() { return efficiency; }
        public void setEfficiency(int efficiency) { this.efficiency = efficiency; }
        public int getSpeed() { return speed; }
        public void setSpeed(int speed) { this.speed = speed; }
    }

    public static class AGVConfig {
        private String id;
        private String name;
        private double x;
        private double z;
        private String status;
        private int battery;
        private String task;
        private int load;
        private String destination;

        public AGVConfig(String id, String name, double x, double z, String status, int battery, String task, int load, String destination) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.z = z;
            this.status = status;
            this.battery = battery;
            this.task = task;
            this.load = load;
            this.destination = destination;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getZ() { return z; }
        public void setZ(double z) { this.z = z; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public int getBattery() { return battery; }
        public void setBattery(int battery) { this.battery = battery; }
        public String getTask() { return task; }
        public void setTask(String task) { this.task = task; }
        public int getLoad() { return load; }
        public void setLoad(int load) { this.load = load; }
        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }
    }

    public static class ConveyorConfig {
        private String id;
        private String name;
        private double x;
        private double z;
        private int length;
        private String color;
        private int speed;
        private String status;

        public ConveyorConfig(String id, String name, double x, double z, int length, String color, int speed, String status) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.z = z;
            this.length = length;
            this.color = color;
            this.speed = speed;
            this.status = status;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getZ() { return z; }
        public void setZ(double z) { this.z = z; }
        public int getLength() { return length; }
        public void setLength(int length) { this.length = length; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
        public int getSpeed() { return speed; }
        public void setSpeed(int speed) { this.speed = speed; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class DeviceConfig {
        private String id;
        private String name;
        private String type;
        private double x;
        private double z;
        private String status;
        private int speed;
        private int efficiency;

        public DeviceConfig(String id, String name, String type, double x, double z, String status, int speed, int efficiency) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.x = x;
            this.z = z;
            this.status = status;
            this.speed = speed;
            this.efficiency = efficiency;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public double getX() { return x; }
        public void setX(double x) { this.x = x; }
        public double getZ() { return z; }
        public void setZ(double z) { this.z = z; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public int getSpeed() { return speed; }
        public void setSpeed(int speed) { this.speed = speed; }
        public int getEfficiency() { return efficiency; }
        public void setEfficiency(int efficiency) { this.efficiency = efficiency; }
    }
}