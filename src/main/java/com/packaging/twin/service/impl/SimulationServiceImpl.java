package com.packaging.twin.service.impl;

import com.packaging.twin.device.DeviceEventListener;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.MaterialItem;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.model.entity.DeviceOeeHourly;
import com.packaging.twin.service.RuleEngineService;
import com.packaging.twin.service.SimulationService;
import com.packaging.twin.service.TwinPersistenceFacade;
import com.packaging.twin.service.WebSocketPushService;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.mapper.DeviceOeeHourlyMapper;
import com.packaging.twin.mapper.ProductionPlanMapper;
import com.packaging.twin.mapper.ProductionLineMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 模拟服务实现类，用于模拟生产线上的物料流动和各站点状态
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SimulationServiceImpl implements SimulationService {

    /**
     * WebSocket推送服务，用于实时推送数据到前端
     */
    private final WebSocketPushService webSocketPushService;
    /**
     * 规则引擎服务，用于处理各站点的业务规则
     */
    private final RuleEngineService ruleEngineService;
    /**
     * 孪生数据持久化门面服务，用于统一处理数据持久化
     */
    private final TwinPersistenceFacade persistenceFacade;
    private final DeviceAlarmMapper deviceAlarmMapper;
    private final DeviceOeeHourlyMapper deviceOeeHourlyMapper;
    private final ProductionPlanMapper productionPlanMapper;
    private final ProductionLineMapper productionLineMapper;

    /**
     * 各站点的物料队列，使用线程安全的ConcurrentHashMap存储
     */
    private final Map<String, Queue<MaterialItem>> stationQueues = new ConcurrentHashMap<>();

    /**
     * 各站点的设备孪生对象
     */
    private final Map<String, BaseDeviceTwin> stationTwins = new ConcurrentHashMap<>();

    /**
     * 各站点的事件监听器
     */
    private final Map<String, DeviceEventListener> stationListeners = new ConcurrentHashMap<>();

    /**
     * 物料计数器，用于生成唯一的物料ID
     */
    private final AtomicLong materialCounter = new AtomicLong(1);
    /**
     * 随机数生成器
     */
    private final Random random = new Random();
    /**
     * 最后一次生成告警的时间戳
     */
    private long lastAlarmTimestamp = 0;
    /**
     * 告警生成间隔（毫秒），每30分钟随机生成一次告警
     */
    private static final long ALARM_MIN_INTERVAL = 30 * 60 * 1000;
    private static final long ALARM_MAX_INTERVAL = 30 * 60 * 1000;

    /**
     * 模拟运行状态控制，true表示正在运行
     */
    private final AtomicBoolean running = new AtomicBoolean(false);
    /**
     * 模拟暂停状态控制，true表示已暂停
     */
    private final AtomicBoolean paused = new AtomicBoolean(false);

    /**
     * 各站点队列的最大容量限制
     */
    private static final int MAX_QUEUE_SIZE = 10;
    /**
     * 物料在站点处理的延迟时间（毫秒）
     */
    private static final long STATION_DELAY_MS = 300;

    /**
     * 离散物料在产线中的工艺路径，严格按：原料机 -> 称重 -> 输送带 -> 贴标 -> 视觉检测 -> 分拣 -> 封箱 -> AGV -> 码垛机。
     */
    private static final String[] STATIONS = {
            "feeder", "weigher", "conveyor", "robot_label",
            "vision", "robot_sort", "sealer", "agv", "palletizer", "wrapper"
    };

    /**
     * 各站点对应的设备类型。
     */
    private static final String[] STATION_TYPES = {
            "feeder", "weigher", "conveyor", "robot",
            "vision", "robot", "sealer", "agv", "palletizer", "wrapper"
    };

    /**
     * 工艺站点索引。
     */
    private static final int IDX_FEEDER = 0;
    private static final int IDX_WEIGHER = 1;
    private static final int IDX_CONVEYOR = 2;
    private static final int IDX_ROBOT_LABEL = 3;
    private static final int IDX_VISION = 4;
    private static final int IDX_ROBOT_SORT = 5;
    private static final int IDX_SEALER = 6;
    private static final int IDX_AGV = 7;
    private static final int IDX_PALLETIZER = 8;
    private static final int IDX_WRAPPER = 9;

    /**
     * 模拟站点 ID → device_info.device_id（与 sql/seed_data.sql 一致），否则 MySQL 无对应行、仪表盘 counter_* 永不更新。
     */
    private static final Map<String, String> STATION_TO_DEVICE_ID;
    private static final Map<String, String> ADDITIONAL_DEVICE_IDS;

    static {
        Map<String, String> map = new HashMap<>();
        map.put("feeder", "FEED_01");
        map.put("weigher", "WEIGH_01");
        map.put("conveyor", "CONV_01");
        map.put("robot_label", "ROBOT_01");
        map.put("vision", "VISION_01");
        map.put("robot_sort", "ROBOT_02");
        map.put("sealer", "SEAL_01");
        map.put("agv", "AGV_01");
        map.put("palletizer", "PALLETIZER_01");
        map.put("wrapper", "WRAP_01");
        STATION_TO_DEVICE_ID = Collections.unmodifiableMap(map);

        Map<String, String> additionalMap = new HashMap<>();
        additionalMap.put("feeder_02", "FEED_02");
        additionalMap.put("weigher_02", "WEIGH_02");
        additionalMap.put("conveyor_02", "CONV_02");
        additionalMap.put("vision_02", "VISION_02");
        additionalMap.put("robot_03", "ROBOT_03");
        additionalMap.put("robot_04", "ROBOT_04");
        additionalMap.put("robot_05", "ROBOT_05");
        additionalMap.put("robot_06", "ROBOT_06");
        additionalMap.put("robot_07", "ROBOT_07");
        additionalMap.put("robot_08", "ROBOT_08");
        additionalMap.put("sealer_02", "SEAL_02");
        additionalMap.put("sealer_03", "SEAL_03");
        additionalMap.put("sealer_04", "SEAL_04");
        additionalMap.put("agv_02", "AGV_02");
        additionalMap.put("agv_03", "AGV_03");
        additionalMap.put("agv_04", "AGV_04");
        additionalMap.put("agv_05", "AGV_05");
        additionalMap.put("agv_06", "AGV_06");
        additionalMap.put("palletizer_02", "PALLETIZER_02");
        additionalMap.put("ctrl_01", "CTRL_01");
        additionalMap.put("ctrl_02", "CTRL_02");
        ADDITIONAL_DEVICE_IDS = Collections.unmodifiableMap(additionalMap);
    }

    private static String resolveMysqlDeviceId(String station) {
        return STATION_TO_DEVICE_ID.get(station);
    }

    /**
     * 总产量统计 - lineA
     */
    private long lineATotalOutput = 0;
    /**
     * 总合格数统计 - lineA
     */
    private long lineATotalPassed = 0;
    /**
     * 总不合格数统计 - lineA
     */
    private long lineATotalFailed = 0;
    
    /**
     * 总产量统计 - lineB
     */
    private long lineBTotalOutput = 0;
    /**
     * 总合格数统计 - lineB
     */
    private long lineBTotalPassed = 0;
    /**
     * 总不合格数统计 - lineB
     */
    private long lineBTotalFailed = 0;

    /**
     * 初始化方法，在服务启动时执行，初始化各站点的孪生对象和事件监听器
     */
    @PostConstruct
    public void init() {
        for (String station : STATIONS) {
            stationQueues.put(station, new LinkedList<>());

            BaseDeviceTwin twin = new BaseDeviceTwin();
            BaseDeviceTwin.Identity identity = new BaseDeviceTwin.Identity();
            identity.setDeviceId(station);
            identity.setType(STATION_TYPES[getStationIndex(station)]);
            twin.setIdentity(identity);
            BaseDeviceTwin.Status status = new BaseDeviceTwin.Status();
            status.setOperationalState("idle");
            status.setControlMode("auto");
            status.setHealthScore(100);
            twin.setStatus(status);
            stationTwins.put(station, twin);

            stationListeners.put(station, createStationListener(station));
        }
        log.info("SimulationService initialized with {} stations", STATIONS.length);
    }

    /**
     * 启动模拟
     */
    @Override
    public void start() {
        running.set(true);
        paused.set(false);
        log.info("Simulation started");
    }

    /**
     * 停止模拟
     */
    @Override
    public void stop() {
        running.set(false);
        paused.set(false);
        for (String station : STATIONS) {
            stationQueues.get(station).clear();
        }
        log.info("Simulation stopped");
    }

    /**
     * 暂停模拟
     */
    @Override
    public void pause() {
        paused.set(true);
        log.info("Simulation paused");
    }

    /**
     * 恢复模拟
     */
    @Override
    public void resume() {
        paused.set(false);
        log.info("Simulation resumed");
    }

    /**
     * 获取模拟运行状态
     */
    @Override
    public boolean isRunning() {
        return running.get();
    }

    /**
     * 获取模拟暂停状态
     */
    @Override
    public boolean isPaused() {
        return paused.get();
    }

    /**
     * 获取模拟状态描述
     */
    @Override
    public String getStatus() {
        if (!running.get()) {
            return "stopped";
        }
        return paused.get() ? "paused" : "running";
    }

    /**
     * 定时任务，每300毫秒执行一次，用于模拟生产流程
     */
    @Scheduled(fixedRate = 300)
    public void simulateProductionFlow() {
        if (!running.get() || paused.get()) {
            return;
        }

        try {
            // lineA: 生成物料（如果需要）
            generateMaterialIfNeeded();
            // lineA: 简化物料流动逻辑，确保能走完流程
            simplifyMaterialFlow();
            // lineB: 生成物料和处理
            simulateLineB();
            // 生成额外设备的数据
            simulateAdditionalDevices();
            // 必要时生成模拟告警
            maybeGenerateAlarm();
            // 定期保存OEE数据
            maybeSaveOeeData();
            // 必要时推送WebSocket数据
            pushWebSocketDataIfNeeded();
        } catch (Exception e) {
            log.error("Simulation error", e);
        }
    }
    
    /**
     * 模拟lineB的数据
     */
    private void simulateLineB() {
        // lineB的物料ID计数
        long lineBMaterialId = materialCounter.get() + 10000;
        
        // 有一定概率让lineB完成产品
        if (random.nextDouble() < 0.3) { // 30%的概率产生一个产品
            lineBTotalOutput++;
            // 95%的概率为良品，5%的概率为不良品
            if (random.nextDouble() < 0.95) {
                lineBTotalPassed++;
                log.debug("LineB completed a good product, total passed: {}", lineBTotalPassed);
            } else {
                lineBTotalFailed++;
                log.debug("LineB had a failed product, total failed: {}", lineBTotalFailed);
            }
        }
    }

    /**
     * 可能生成模拟告警
     */
    private void maybeGenerateAlarm() {
        long now = System.currentTimeMillis();
        long interval;
        if (ALARM_MAX_INTERVAL > ALARM_MIN_INTERVAL) {
            interval = ALARM_MIN_INTERVAL + Math.abs(random.nextLong() % (ALARM_MAX_INTERVAL - ALARM_MIN_INTERVAL));
        } else {
            interval = ALARM_MIN_INTERVAL;
        }
        
        if (now - lastAlarmTimestamp > interval) {
            generateRandomAlarm();
            lastAlarmTimestamp = now;
        }
    }

    /**
     * 生成随机设备告警
     */
    private void generateRandomAlarm() {
        // 告警消息模板
        String[] alarmMessages = {
            "温度偏高，请检查散热系统",
            "传感器信号异常",
            "传送带速度波动超过阈值",
            "包装机封口温度不稳定",
            "视觉检测失败率上升",
            "机械臂负载异常",
            "AGV电量低，建议尽快充电",
            "码垛机定位精度下降",
            "原料仓料位偏低",
            "称重模块校准提醒"
        };
        
        // 设备列表
        String[] deviceIds = {
            "FEED_01", "FEED_02",
            "WEIGH_01", "WEIGH_02",
            "CONV_01", "CONV_02",
            "SEAL_01", "SEAL_02", "SEAL_03", "SEAL_04",
            "VISION_01", "VISION_02",
            "PALLETIZER_01", "PALLETIZER_02",
            "WRAP_01",
            "ROBOT_01", "ROBOT_02", "ROBOT_03", "ROBOT_04",
            "AGV_01", "AGV_02", "AGV_03", "AGV_04", "AGV_05", "AGV_06",
            "CTRL_01", "CTRL_02"
        };
        
        // 随机选择告警
        String message = alarmMessages[random.nextInt(alarmMessages.length)];
        String deviceId = deviceIds[random.nextInt(deviceIds.length)];
        String severity = random.nextDouble() > 0.7 ? "alarm" : "warning"; // 30%是严重告警，70%是警告
        
        // 保存告警到数据库
        DeviceAlarm alarm = new DeviceAlarm();
        alarm.setDeviceId(deviceId);
        alarm.setAlarmCode(severity.toUpperCase() + "_" + System.currentTimeMillis() % 10000);
        alarm.setAlarmMessage(message);
        alarm.setSeverity(severity);
        alarm.setTriggerTime(LocalDateTime.now());
        alarm.setResolvedTime(null); // 未解决
        
        try {
            deviceAlarmMapper.insert(alarm);
            log.info("Generated simulated alarm: device={}, severity={}, message={}", deviceId, severity, message);
            
            // 同时推送告警到WebSocket
            if (webSocketPushService != null) {
                webSocketPushService.sendAlarm(alarm);
            }
        } catch (Exception e) {
            log.error("Failed to save simulated alarm", e);
        }
    }

    /**
     * 定期保存OEE数据到device_oee_hourly表（每5分钟一次）
     */
    private long lastOeeSaveTime = 0;
    private static final long OEE_SAVE_INTERVAL = 5 * 60 * 1000; // 5分钟

    private void maybeSaveOeeData() {
        long now = System.currentTimeMillis();
        if (now - lastOeeSaveTime < OEE_SAVE_INTERVAL) {
            return;
        }
        lastOeeSaveTime = now;

        // 为每个模拟设备保存OEE数据
        for (Map.Entry<String, String> entry : STATION_TO_DEVICE_ID.entrySet()) {
            saveDeviceOeeData(entry.getValue());
        }
        for (Map.Entry<String, String> entry : ADDITIONAL_DEVICE_IDS.entrySet()) {
            saveDeviceOeeData(entry.getValue());
        }
    }

    /**
     * 保存单个设备的OEE数据
     */
    private void saveDeviceOeeData(String deviceId) {
        try {
            DeviceOeeHourly oee = new DeviceOeeHourly();
            oee.setDeviceId(deviceId);
            oee.setStatDate(LocalDate.now());
            oee.setStatHour(LocalDateTime.now().getHour());
            oee.setRecordTime(LocalDateTime.now());
            
            // 生成模拟OEE数据，根据设备类型不同基础值有差异
            double baseOee;
            if (deviceId.contains("AGV")) {
                baseOee = 88.0;
            } else if (deviceId.contains("ROBOT")) {
                baseOee = 92.0;
            } else if (deviceId.contains("VISION")) {
                baseOee = 95.0;
            } else if (deviceId.contains("SEAL")) {
                baseOee = 87.0;
            } else {
                baseOee = 85.0;
            }
            
            // 添加随机波动
            double variation = (random.nextDouble() - 0.5) * 8.0; // ±4%
            double oeeValue = Math.max(70.0, Math.min(99.0, baseOee + variation));
            oee.setOee(Math.round(oeeValue * 10.0) / 10.0);
            oee.setOeeValue(Math.round(oeeValue * 10.0) / 10.0);
            
            // 生成其他相关指标
            double availability = Math.max(80.0, Math.min(99.0, 92.0 + (random.nextDouble() - 0.5) * 6.0));
            double performance = Math.max(75.0, Math.min(98.0, 90.0 + (random.nextDouble() - 0.5) * 8.0));
            double quality = Math.max(90.0, Math.min(99.5, 96.0 + (random.nextDouble() - 0.5) * 4.0));
            
            oee.setAvailability(Math.round(availability * 10.0) / 10.0);
            oee.setPerformance(Math.round(performance * 10.0) / 10.0);
            oee.setQualityRate(Math.round(quality * 10.0) / 10.0);
            oee.setQuality(Math.round(quality * 10.0) / 10.0);
            
            // 运行时间和产量
            int runMinutes = Math.max(30, Math.min(60, 55 + random.nextInt(10) - 5));
            oee.setRunTimeMinutes(runMinutes);
            oee.setStopTimeMinutes(60 - runMinutes);
            oee.setProcessedCount(100 + random.nextInt(50));
            oee.setOutputCount((long) (80 + random.nextInt(40)));
            long passCount = (long) (oee.getOutputCount() * (quality / 100.0));
            oee.setPassCount(passCount);
            oee.setFailCount(oee.getOutputCount() - passCount);
            oee.setOperationalState(random.nextDouble() > 0.1 ? "running" : "idle");
            
            // 保存到数据库
            persistenceFacade.saveDeviceOeeHourly(oee);
            log.debug("Saved OEE data for device: {}, oee={}", deviceId, oeeValue);
        } catch (Exception e) {
            log.error("Failed to save OEE data for device: {}", deviceId, e);
        }
    }

    /**
     * 简化物料流动逻辑 - 更直接的实现
     */
    private void simplifyMaterialFlow() {
        // 从最后一个站开始处理，避免物料被覆盖
        for (int i = STATIONS.length - 1; i >= 0; i--) {
            processStation(i);
        }
    }

    /**
     * 处理单个站点的物料
     */
    private void processStation(int stationIdx) {
        Queue<MaterialItem> queue = stationQueues.get(STATIONS[stationIdx]);
        if (queue == null || queue.isEmpty()) return;

        MaterialItem item = queue.peek();
        if (item == null) return;

        // 检查是否到了可以移动的时间
        if (!item.getEntryTime().plusMillis(STATION_DELAY_MS).isBefore(Instant.now())) {
            return;
        }

        // 处理不同站点
        if (stationIdx == IDX_PALLETIZER) {
            // 完成包装流程
            completeProcess(item, queue);
        } else if (stationIdx == IDX_ROBOT_SORT) {
            // 分拣站点：检查是否合格
            boolean qualified = item.isLabelQualified() && item.getDefectCode() == null;
            queue.poll();
            if (qualified) {
                // 合格，继续前进
                moveToNextStation(item, stationIdx);
            } else {
                // 不合格，扔掉
                lineATotalFailed++;
                item.setCurrentTask("rejected");
                writeAndPushStationData(STATIONS[stationIdx], item.getMaterialId(), buildSortData(item, false));
                log.info("Material {} rejected at sort", item.getMaterialId());
            }
        } else {
            // 普通站点，直接移到下一站
            queue.poll();
            moveToNextStation(item, stationIdx);
        }
    }

    /**
     * 完成物料加工流程 - lineA
     */
    private void completeProcess(MaterialItem item, Queue<MaterialItem> queue) {
        queue.poll();
        lineATotalOutput++;
        lineATotalPassed++;
        log.info("Material {} completed! Total lineA: {}", item.getMaterialId(), lineATotalOutput);
        writeAndPushStationData(STATIONS[IDX_WRAPPER], item.getMaterialId(), generateSensorDataForStation(STATIONS[IDX_WRAPPER], item));
    }
    
    /**
     * 完成物料加工流程 - lineB
     */
    private void completeProcessLineB(MaterialItem item, Queue<MaterialItem> queue) {
        queue.poll();
        lineBTotalOutput++;
        lineBTotalPassed++;
        log.info("Material {} completed! Total lineB: {}", item.getMaterialId(), lineBTotalOutput);
    }

    /**
     * 移到下一站
     */
    private void moveToNextStation(MaterialItem item, int currentIdx) {
        int nextIdx = currentIdx + 1;
        if (nextIdx >= STATIONS.length) return;

        String nextStation = STATIONS[nextIdx];
        item.moveToNextStation(nextStation, Instant.now());
        stationQueues.get(nextStation).offer(item);
        writeAndPushStationData(nextStation, item.getMaterialId(), generateSensorDataForStation(nextStation, item));
        log.debug("Material {} moved from {} to {}", item.getMaterialId(), STATIONS[currentIdx], nextStation);
    }

    /**
     * 模拟额外设备的数据生成
     */
    private void simulateAdditionalDevices() {
        // 原料机-B
        Map<String, Object> feeder2Data = new HashMap<>();
        feeder2Data.put("operationalState", "running");
        feeder2Data.put("sensors.outputCount", 1);
        feeder2Data.put("status", "running");
        feeder2Data.put("sensor_speed", 100.0 + (Math.random() * 20 - 10));
        feeder2Data.put("health_score", 96 + (int)(Math.random() * 4));
        feeder2Data.put("oee", 94 + (Math.random() * 6 - 3));
        writeAdditionalDeviceData("feeder_02", feeder2Data);

        // 称重模块-02
        Map<String, Object> weigher2Data = new HashMap<>();
        weigher2Data.put("operationalState", "running");
        weigher2Data.put("sensors.currentWeight", 50.0 + (Math.random() * 10 - 5));
        weigher2Data.put("sensors.speed", 2.0 + (Math.random() * 1 - 0.5));
        weigher2Data.put("status", "running");
        weigher2Data.put("health_score", 94 + (int)(Math.random() * 6));
        weigher2Data.put("oee", 92 + (Math.random() * 6 - 3));
        writeAdditionalDeviceData("weigher_02", weigher2Data);

        // 主输送线B
        Map<String, Object> conveyor2Data = new HashMap<>();
        conveyor2Data.put("operationalState", "running");
        conveyor2Data.put("sensors.speed", 35 + (int)(Math.random() * 10 - 5));
        conveyor2Data.put("sensors.load", 70 + (int)(Math.random() * 20));
        conveyor2Data.put("status", "running");
        conveyor2Data.put("health_score", 93 + (int)(Math.random() * 7));
        conveyor2Data.put("oee", 91 + (Math.random() * 6 - 3));
        writeAdditionalDeviceData("conveyor_02", conveyor2Data);

        // 视觉检测-02
        boolean vision2Pass = Math.random() > 0.12;
        Map<String, Object> vision2Data = new HashMap<>();
        vision2Data.put("operationalState", "running");
        vision2Data.put("sensors.pass", vision2Pass);
        vision2Data.put("sensors.confidence", 0.88 + Math.random() * 0.1);
        vision2Data.put("sensors.defectCode", vision2Pass ? "none" : "LABEL_DEFECT_" + (int)(Math.random() * 3 + 1));
        vision2Data.put("status", vision2Pass ? "running" : "warning");
        vision2Data.put("sensor_speed", 60.0);
        vision2Data.put("health_score", 96 + (int)(Math.random() * 4));
        vision2Data.put("oee", 95 + (Math.random() * 6 - 3));
        writeAdditionalDeviceData("vision_02", vision2Data);

        // 机械臂 03-08
        // 工艺顺序：上料 → 贴标 → 分拣 → 装箱
        // 机械臂01，05：上料 | 机械臂02，06：贴标 | 机械臂03，07：分拣 | 机械臂04，08：装箱
        simulateRobot("robot_03", "sort", 97, 70);
        simulateRobot("robot_04", "pack", 0, 0);
        simulateRobot("robot_05", "feed", 96, 80);
        simulateRobot("robot_06", "label", 94, 75);
        simulateRobot("robot_07", "sort", 99, 70);
        simulateRobot("robot_08", "pack", 85, 0);

        // 封箱机 02-04
        simulateSealer("sealer_02", 93, 24);
        simulateSealer("sealer_03", 92, 25);
        simulateSealer("sealer_04", 91, 24);

        // AGV 02-06
        simulateAGV("agv_02", 92, "transport");
        simulateAGV("agv_03", 90, "transport");
        simulateAGV("agv_04", 95, "transport");
        simulateAGV("agv_05", 22, "charging");
        simulateAGV("agv_06", 95, "idle");

        // 码垛机-02
        Map<String, Object> palletizer2Data = new HashMap<>();
        palletizer2Data.put("operationalState", "maintenance");
        palletizer2Data.put("status", "maintenance");
        palletizer2Data.put("sensor_speed", 0.0);
        palletizer2Data.put("health_score", 88);
        writeAdditionalDeviceData("palletizer_02", palletizer2Data);

        // 控制柜
        Map<String, Object> ctrl1Data = new HashMap<>();
        ctrl1Data.put("operationalState", "running");
        ctrl1Data.put("status", "running");
        ctrl1Data.put("health_score", 99);
        writeAdditionalDeviceData("ctrl_01", ctrl1Data);

        Map<String, Object> ctrl2Data = new HashMap<>();
        ctrl2Data.put("operationalState", "running");
        ctrl2Data.put("status", "running");
        ctrl2Data.put("health_score", 99);
        writeAdditionalDeviceData("ctrl_02", ctrl2Data);
    }

    /**
     * 模拟机械臂数据
     */
    private void simulateRobot(String deviceKey, String task, int baseEfficiency, int baseSpeed) {
        Map<String, Object> data = new HashMap<>();
        String state = "maintenance".equals(task) ? "maintenance" : ("wait".equals(task) ? "idle" : "running");
        data.put("operationalState", state);
        data.put("sensors.actionCount", 1);
        data.put("sensors.task", task);
        data.put("status", state);
        if (!"wait".equals(task) && !"maintenance".equals(task)) {
            data.put("sensor_speed", baseSpeed + (int)(Math.random() * 10 - 5));
            data.put("health_score", baseEfficiency + (int)(Math.random() * 4 - 2));
            data.put("oee", baseEfficiency + (Math.random() * 6 - 3));
        } else {
            data.put("sensor_speed", 0.0);
            data.put("health_score", baseEfficiency);
            data.put("oee", 0.0);
        }
        writeAdditionalDeviceData(deviceKey, data);
    }

    /**
     * 模拟封箱机数据
     */
    private void simulateSealer(String deviceKey, int baseHealth, int baseSpeed) {
        Map<String, Object> data = new HashMap<>();
        data.put("operationalState", "running");
        data.put("sensors.temperature", 60.0 + (Math.random() * 30 - 15));
        data.put("sensors.pressure", 0.8 + (Math.random() * 0.2));
        data.put("status", "running");
        data.put("sensor_speed", baseSpeed + (Math.random() * 4 - 2));
        data.put("health_score", baseHealth + (int)(Math.random() * 4 - 2));
        data.put("oee", baseHealth + (Math.random() * 6 - 3));
        writeAdditionalDeviceData(deviceKey, data);
    }

    /**
     * 模拟AGV数据
     */
    private void simulateAGV(String deviceKey, int baseBattery, String task) {
        Map<String, Object> data = new HashMap<>();
        String state = "charging".equals(task) ? "charging" : ("idle".equals(task) ? "idle" : "running");
        data.put("operationalState", state);
        int battery = baseBattery;
        if (!"charging".equals(task)) {
            battery = Math.max(20, baseBattery - (int)(Math.random() * 5));
        } else {
            battery = Math.min(100, baseBattery + (int)(Math.random() * 3));
        }
        data.put("sensors.battery", battery);
        data.put("sensors.task", task);
        data.put("status", battery < 25 ? "warning" : state);
        data.put("sensor_speed", "idle".equals(task) ? 0.0 : (1.0 + Math.random() * 0.5));
        data.put("health_score", 94 + (int)(Math.random() * 6));
        writeAdditionalDeviceData(deviceKey, data);
    }

    /**
     * 写入额外设备的数据
     */
    private void writeAdditionalDeviceData(String deviceKey, Map<String, Object> data) {
        String mysqlDeviceId = ADDITIONAL_DEVICE_IDS.get(deviceKey);
        if (mysqlDeviceId != null) {
            persistenceFacade.syncOperationalSnapshotFromSimulation(mysqlDeviceId, data);
        }
    }

    /**
     * 根据需要生成新的物料
     */
    private void generateMaterialIfNeeded() {
        Queue<MaterialItem> feederQueue = stationQueues.get("feeder");
        if (feederQueue.size() < MAX_QUEUE_SIZE) {
            String materialId = "MAT-" + String.format("%03d", materialCounter.getAndIncrement());
            MaterialItem item = new MaterialItem(materialId, "feeder", Instant.now());
            item.setWeight(50.0 + (Math.random() * 4.0)); // 50-54之间的合理重量
            item.setCurrentTask("feeding");
            feederQueue.offer(item);
            log.debug("New material generated: {}", materialId);
            writeAndPushStationData("feeder", item.getMaterialId(), generateSensorDataForStation("feeder", item));
        }
    }

    /**
     * 将物料从一个站点移动到下一个站点
     */
    private void moveMaterialsThroughStations() {
        moveFromFeederToWeigher();
        moveFromWeigherToConveyor();
        moveFromConveyorToLabelRobot();
        moveFromLabelRobotToVision();
        moveFromVisionToSortRobot();
        moveFromSortRobotToSealer();
        moveFromSealerToAgv();
        moveFromAgvToPalletizer();
        completeAtWrapper();
    }

    private void moveFromFeederToWeigher() {
        moveHeadMaterial(IDX_FEEDER, IDX_WEIGHER, item -> item.getEntryTime().plusMillis(300).isBefore(Instant.now()));
    }

    private void moveFromWeigherToConveyor() {
        // 称重站只检查时间延迟，不做重量过滤（避免物料卡住）
        moveHeadMaterial(IDX_WEIGHER, IDX_CONVEYOR, item -> true);
    }

    private void moveFromConveyorToLabelRobot() {
        moveHeadMaterial(IDX_CONVEYOR, IDX_ROBOT_LABEL, item -> true);
    }

    private void moveFromLabelRobotToVision() {
        moveHeadMaterial(IDX_ROBOT_LABEL, IDX_VISION, item -> true);
    }

    private void moveFromVisionToSortRobot() {
        moveHeadMaterial(IDX_VISION, IDX_ROBOT_SORT, item -> true);
    }

    private void moveFromSortRobotToSealer() {
        Queue<MaterialItem> queue = stationQueues.get(STATIONS[IDX_ROBOT_SORT]);
        MaterialItem item = queue.peek();
        if (item == null || !item.getEntryTime().plusMillis(STATION_DELAY_MS).isBefore(Instant.now())) {
            return;
        }
        queue.poll();
        boolean qualified = item.isLabelQualified() && item.getDefectCode() == null;
        if (!qualified) {
            lineATotalFailed++;
            item.setCurrentTask("rejected");
            writeAndPushStationData(STATIONS[IDX_ROBOT_SORT], item.getMaterialId(), buildSortData(item, false));
            log.debug("Material {} rejected at sort stage", item.getMaterialId());
            return;
        }
        item.setCurrentTask("sealing");
        moveToNextStationAndPush(item, IDX_ROBOT_SORT, IDX_SEALER);
    }

    private void moveFromSealerToAgv() {
        moveHeadMaterial(IDX_SEALER, IDX_AGV, item -> true);
    }

    private void moveFromAgvToPalletizer() {
        moveHeadMaterial(IDX_AGV, IDX_PALLETIZER, item -> true);
    }

    private void completeAtWrapper() {
        Queue<MaterialItem> queue = stationQueues.get(STATIONS[IDX_PALLETIZER]);
        MaterialItem item = queue.peek();
        if (item == null || !item.getEntryTime().plusMillis(STATION_DELAY_MS).isBefore(Instant.now())) {
            return;
        }
        queue.poll();
        item.moveToNextStation(STATIONS[IDX_WRAPPER], Instant.now());
        stationQueues.get(STATIONS[IDX_WRAPPER]).offer(item);
        lineATotalOutput++;
        lineATotalPassed++;
        writeAndPushStationData(STATIONS[IDX_WRAPPER], item.getMaterialId(), generateSensorDataForStation(STATIONS[IDX_WRAPPER], item));
    }

    private void moveHeadMaterial(int currentIdx, int nextIdx, java.util.function.Predicate<MaterialItem> readyPredicate) {
        Queue<MaterialItem> currentQueue = stationQueues.get(STATIONS[currentIdx]);
        Queue<MaterialItem> nextQueue = stationQueues.get(STATIONS[nextIdx]);
        MaterialItem item = currentQueue.peek();
        if (item == null || !readyPredicate.test(item)) {
            return;
        }
        if (!item.getEntryTime().plusMillis(STATION_DELAY_MS).isBefore(Instant.now())) {
            return;
        }
        currentQueue.poll();
        moveToNextStationAndPush(item, currentIdx, nextIdx);
        nextQueue.offer(item);
    }

    private void moveToNextStationAndPush(MaterialItem item, int currentIdx, int nextIdx) {
        String currentStation = STATIONS[currentIdx];
        String nextStation = STATIONS[nextIdx];
        DeviceEventListener currentListener = stationListeners.get(currentStation);
        if (currentListener != null) {
            currentListener.onStateChanged("processing", "completed");
        }
        item.moveToNextStation(nextStation, Instant.now());
        BaseDeviceTwin nextTwin = stationTwins.get(nextStation);
        if (nextTwin != null && nextTwin.getStatus() != null) {
            String oldState = nextTwin.getStatus().getOperationalState();
            nextTwin.getStatus().setOperationalState("running");
            DeviceEventListener nextListener = stationListeners.get(nextStation);
            if (nextListener != null) {
                nextListener.onStateChanged(oldState, "running");
            }
        }
        Map<String, Object> sensorData = generateSensorDataForStation(nextStation, item);
        writeAndPushStationData(nextStation, item.getMaterialId(), sensorData);
        log.debug("Material {} moved from {} to {}", item.getMaterialId(), currentStation, nextStation);
    }

    private Map<String, Object> buildSortData(MaterialItem item, boolean qualified) {
        Map<String, Object> data = new HashMap<>();
        data.put("operationalState", "running");
        data.put("sensors.result", qualified ? "pass" : "fail");
        data.put("sensors.materialId", item.getMaterialId());
        data.put("sensors.defectCode", item.getDefectCode());
        data.put("status", qualified ? "running" : "alarm");
        return data;
    }

    /**
     * 为指定站点生成传感器数据
     */
    private Map<String, Object> generateSensorDataForStation(String station, MaterialItem item) {
        Map<String, Object> data = new HashMap<>();
        Instant now = Instant.now();

        // 根据不同站点生成不同的传感器数据
        switch (station) {
            case "feeder":
                data.put("operationalState", "running");
                data.put("sensors.outputCount", 1);
                data.put("status", "running");
                break;

            case "weigher":
                // 模拟重量数据
                double weight = 50.0 + (Math.random() * 10 - 5);
                data.put("operationalState", "running");
                data.put("sensors.currentWeight", Math.round(weight * 100.0) / 100.0);
                data.put("sensors.speed", 2.0 + (Math.random() * 1 - 0.5));
                data.put("status", "running");
                break;

            case "conveyor":
                // 模拟传送带速度和负载
                double speed = 2.0 + (Math.random() * 1 - 0.5);
                data.put("operationalState", "running");
                data.put("sensors.speed", Math.round(speed * 100.0) / 100.0);
                data.put("sensors.load", 75 + (int)(Math.random() * 20));
                data.put("status", "running");
                break;

            case "robot_label":
                // 模拟机器人贴标数据
                data.put("operationalState", "running");
                data.put("sensors.actionCount", 1);
                data.put("sensors.position", "labeling");
                data.put("status", "running");
                break;

            case "vision":
                // 模拟视觉检测数据：贴标是否合格由此站点决定，并写回物料对象
                boolean pass = Math.random() > 0.05; // 降低不合格率到5%，让大部分物料通过
                String defectCode = pass ? null : "LABEL_DEFECT_" + (int) (Math.random() * 3 + 1);
                item.setLabelQualified(pass);
                item.setDefectCode(defectCode);
                data.put("operationalState", "running");
                data.put("sensors.pass", pass);
                data.put("sensors.confidence", 0.88 + Math.random() * 0.1);
                data.put("sensors.defectCode", pass ? "none" : defectCode);
                data.put("status", pass ? "running" : "warning");
                // 不在 vision 站点增加 totalFailed，避免重复计数
                break;

            case "robot_sort":
                // 分拣机械臂：根据视觉结果决定去向，不合格则移出产线
                boolean qualified = item.isLabelQualified() && item.getDefectCode() == null;
                data.put("operationalState", "running");
                data.put("sensors.actionCount", 1);
                data.put("sensors.position", qualified ? "to_sealer" : "reject_bin");
                data.put("sensors.pass", qualified);
                data.put("sensors.defectCode", qualified ? "none" : item.getDefectCode());
                data.put("status", qualified ? "running" : "warning");
                break;

            case "sealer":
                // 模拟封口机温度和压力数据
                double temp = 60.0 + (Math.random() * 30 - 15);
                data.put("operationalState", "running");
                data.put("sensors.temperature", Math.round(temp * 10.0) / 10.0);
                data.put("sensors.pressure", 0.8 + (Math.random() * 0.2));
                data.put("status", "running");
                break;

            case "agv":
                // AGV 负责把合格物料运送到码垛机，电量不足时转入充电
                int battery = 95 - (int) (Math.random() * 4);
                item.setCurrentTask(battery < 25 ? "charging" : "transporting_to_palletizer");
                data.put("operationalState", battery < 25 ? "charging" : "running");
                data.put("sensors.battery", battery);
                data.put("sensors.positionX", 38 + (int) (Math.random() * 30));
                data.put("sensors.positionZ", item.isLabelQualified() ? (item.getMaterialId().hashCode() % 2 == 0 ? -25 : 25) : 0);
                data.put("sensors.task", item.isLabelQualified() ? "to_palletizer" : "hold");
                data.put("status", battery < 25 ? "warning" : "running");
                break;

            case "palletizer":
                // 码垛机接收 AGV 运来的成品箱
                data.put("operationalState", "running");
                data.put("sensors.palletCount", lineATotalOutput);
                data.put("sensors.stackHeight", 1 + (int) (Math.random() * 3));
                data.put("sensors.currentBatch", item.getMaterialId());
                data.put("status", "running");
                break;

            case "wrapper":
                // 场景最后的包装完成点
                data.put("operationalState", "running");
                data.put("sensors.wrapSpeed", 24.0 + (Math.random() * 4 - 2));
                data.put("sensors.tension", 2.3 + (Math.random() * 0.4));
                data.put("sensors.layers", 3 + (int) (Math.random() * 2));
                data.put("sensors.finalOutput", lineATotalOutput + 1);
                data.put("status", "running");
                break;
        }

        // 添加物料ID和时间戳
        data.put("materialId", item.getMaterialId());
        data.put("timestamp", now.toString());

        return data;
    }

    /**
     * 写入并推送站点数据
     */
    private void writeAndPushStationData(String station, String materialId, Map<String, Object> sensorData) {
        DeviceEventListener listener = stationListeners.get(station);
        if (listener != null) {
            listener.onEvent("sensorUpdate", sensorData);

            Map<String, Object> cycleData = new HashMap<>();
            cycleData.put("totalProcessed", 1);
            if ("vision".equals(station) && Boolean.FALSE.equals(sensorData.get("sensors.pass"))) {
                cycleData.put("badCount", 1);
            } else if ("robot_sort".equals(station) && Boolean.FALSE.equals(sensorData.get("sensors.pass"))) {
                cycleData.put("badCount", 1);
            } else {
                cycleData.put("goodCount", 1);
            }
            listener.onCycleCompleted(cycleData);
        }

        webSocketPushService.sendFullDeviceState(station, sensorData);

        String mysqlDeviceId = resolveMysqlDeviceId(station);
        if (mysqlDeviceId != null) {
            persistenceFacade.syncOperationalSnapshotFromSimulation(mysqlDeviceId, sensorData);
        }

        ruleEngineService.evaluateRules(
                Optional.ofNullable(mysqlDeviceId).orElse(station),
                STATION_TYPES[getStationIndex(station)],
                sensorData);
    }

    /**
     * 获取站点索引
     */
    private int getStationIndex(String station) {
        for (int i = 0; i < STATIONS.length; i++) {
            if (STATIONS[i].equals(station)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 创建站点事件监听器
     */
    private DeviceEventListener createStationListener(String stationId) {
        final String mysqlDeviceId = resolveMysqlDeviceId(stationId);
        return new DeviceEventListener() {
            @Override
            public void onStateChanged(String from, String to) {
                persistenceFacade.writeStatusChange(stationId, from, to, Instant.now());
            }

            @Override
            public void onAlarm(BaseDeviceTwin.Alarm alarm) {
                persistenceFacade.saveAlarm(
                        mysqlDeviceId != null ? mysqlDeviceId : stationId,
                        alarm);
            }

            @Override
            public void onCycleCompleted(Map<String, Object> data) {
                if (data != null) {
                    persistenceFacade.writeCounterData(stationId, "totalProcessed",
                        ((Number) data.getOrDefault("totalProcessed", 0)).longValue(), Instant.now());
                    if (data.containsKey("goodCount")) {
                        persistenceFacade.writeCounterData(stationId, "goodCount",
                            ((Number) data.get("goodCount")).longValue(), Instant.now());
                    }
                    if (data.containsKey("badCount")) {
                        persistenceFacade.writeCounterData(stationId, "badCount",
                            ((Number) data.get("badCount")).longValue(), Instant.now());
                    }
                }
            }

            @Override
            public void onEvent(String eventType, Map<String, Object> data) {
                if ("sensorUpdate".equals(eventType) && data != null) {
                    for (Map.Entry<String, Object> entry : data.entrySet()) {
                        if (entry.getValue() instanceof Number) {
                            persistenceFacade.writeSensorData(stationId, entry.getKey(),
                                (Number) entry.getValue(), Instant.now());
                        }
                    }
                }
            }
        };
    }

    /**
     * 必要时推送WebSocket数据
     */
    private void pushWebSocketDataIfNeeded() {
        if (webSocketPushService.shouldPushProductionData()) {
            // 计算总体数据
            long totalOutput = lineATotalOutput + lineBTotalOutput;
            long totalPassed = lineATotalPassed + lineBTotalPassed;
            long totalFailed = lineATotalFailed + lineBTotalFailed;
            
            // 从数据库读取今日计划产量
            long planOutput = getTodayPlanOutput();
            double planCompletion = planOutput > 0 ? Math.min(100.0, Math.round(((double) totalOutput / planOutput) * 1000.0) / 10.0) : 0;
            
            // 构建生产数据 - 使用与TodayDashboardVO相同的字段名，以及兼容的别名
            Map<String, Object> productionData = new HashMap<>();
            // 主要字段
            productionData.put("totalLineOutput", totalOutput);
            productionData.put("totalPlanCompletion", planCompletion);
            productionData.put("totalOee", calculateOEE());
            productionData.put("totalQualityRate", calculateQualityRate(totalOutput, totalPassed));
            productionData.put("goodCount", totalPassed);
            productionData.put("badCount", totalFailed);
            productionData.put("todayPlanOutput", planOutput);
            productionData.put("todayActualOutput", totalOutput);
            productionData.put("todayRemainingOutput", Math.max(0, planOutput - totalOutput));
            productionData.put("lines", getLineStatus());
            
            // 兼容字段别名（供前端使用）
            productionData.put("todayTotalOutput", totalOutput);
            productionData.put("oee", calculateOEE());
            productionData.put("quality", calculateQualityRate(totalOutput, totalPassed));

            // 推送生产数据
            webSocketPushService.sendProductionData(productionData);

            // 更新lineA的数据到PALLETIZER_01
            String palletizerMysqlId = resolveMysqlDeviceId("palletizer");
            if (palletizerMysqlId != null) {
                persistenceFacade.syncLineAggregateCountersFromSimulation(
                        palletizerMysqlId,
                        lineATotalOutput,
                        lineATotalPassed,
                        lineATotalFailed,
                        calculateOEE());
            }
            
            // 更新lineB的数据到PALLETIZER_02
            String palletizer2MysqlId = "PALLETIZER_02";
            persistenceFacade.syncLineAggregateCountersFromSimulation(
                    palletizer2MysqlId,
                    lineBTotalOutput,
                    lineBTotalPassed,
                    lineBTotalFailed,
                    calculateOEE());
        }
    }
    
    /**
     * 从数据库获取今日计划产量
     */
    private long getTodayPlanOutput() {
        try {
            // 尝试从ProductionPlan表获取今日计划
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.packaging.twin.model.entity.ProductionPlan> queryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            queryWrapper.eq("plan_date", java.time.LocalDate.now());
            java.util.List<com.packaging.twin.model.entity.ProductionPlan> plans = 
                productionPlanMapper.selectList(queryWrapper);
            
            long planOutput = plans.stream()
                .mapToLong(plan -> plan.getPlannedOutput() != null ? plan.getPlannedOutput() : 0)
                .sum();
            
            if (planOutput > 0) {
                return planOutput;
            }
            
            // 如果ProductionPlan表没有数据，尝试从ProductionLine表获取
            java.util.List<com.packaging.twin.model.entity.ProductionLine> lines = 
                productionLineMapper.selectList(null);
            
            return lines.stream()
                .mapToLong(line -> line.getTargetOutput() != null ? line.getTargetOutput() : 0)
                .sum();
        } catch (Exception e) {
            log.error("Failed to get today plan output from database, using default", e);
            return 1500L; // 默认值
        }
    }
    
    /**
     * 计算计划完成率
     */
    private double calculatePlanCompletion(long totalOutput) {
        long planOutput = 1500L; // 总计划产量
        if (planOutput <= 0) return 0.0;
        return Math.min(100.0, Math.round(((double) totalOutput / planOutput) * 1000.0) / 10.0);
    }
    
    /**
     * 计算合格率
     */
    private double calculateQualityRate(long totalOutput, long totalPassed) {
        if (totalOutput <= 0) return 0.0;
        return Math.round(((double) totalPassed / totalOutput) * 1000.0) / 10.0;
    }

    /**
     * 计算设备综合效率(OEE)
     */
    private double calculateOEE() {
        long totalOutput = lineATotalOutput + lineBTotalOutput;
        if (totalOutput == 0) return 0;
        long totalPassed = lineATotalPassed + lineBTotalPassed;
        double quality = (double) totalPassed / totalOutput * 100;
        return Math.round(quality * 10.0) / 10.0;
    }

    /**
     * 获取产线状态
     */
    private Map<String, Object>[] getLineStatus() {
        Map<String, Object>[] lines = new Map[2];
        
        // lineA - 主包装线A
        Map<String, Object> lineA = new HashMap<>();
        lineA.put("id", "lineA");
        lineA.put("name", "主包装线A");
        lineA.put("output", lineATotalOutput);
        lineA.put("speed", 45);
        lineA.put("load", 78);
        lineA.put("status", running.get() ? "running" : "idle");
        lines[0] = lineA;
        
        // lineB - 辅助包装线B
        Map<String, Object> lineB = new HashMap<>();
        lineB.put("id", "lineB");
        lineB.put("name", "辅助包装线B");
        lineB.put("output", lineBTotalOutput);
        lineB.put("speed", 30);
        lineB.put("load", 65);
        lineB.put("status", running.get() ? "running" : "idle");
        lines[1] = lineB;
        
        return lines;
    }

    /**
     * 获取模拟统计数据
     */
    public Map<String, Object> getSimulationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("status", getStatus());
        stats.put("lineAOutput", lineATotalOutput);
        stats.put("lineAPassed", lineATotalPassed);
        stats.put("lineAFailed", lineATotalFailed);
        stats.put("lineBOutput", lineBTotalOutput);
        stats.put("lineBPassed", lineBTotalPassed);
        stats.put("lineBFailed", lineBTotalFailed);
        stats.put("oee", calculateOEE());
        stats.put("materialCounter", materialCounter.get());
        return stats;
    }
}