package com.packaging.twin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.entity.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TwinPersistenceFacade {

    private final DeviceInfoService deviceInfoService;
    private final DeviceCurrentStatusService currentStatusService;
    private final DeviceAlarmService alarmService;
    private final DeviceParametersService deviceParametersService;
    private final ProductionBatchService productionBatchService;
    private final QualityRecordService qualityRecordService;
    private final AgvMissionService agvMissionService;
    private final ParameterChangeHistoryService parameterChangeHistoryService;
    private final DeviceOeeHourlyService deviceOeeHourlyService;
    private final InfluxWriteService influxWriteService;
    private final ObjectMapper objectMapper;

    @Transactional
    public void saveOrUpdateDeviceInfo(BaseDeviceTwin.Identity identity, String protocol) {
        DeviceInfo info = new DeviceInfo();
        info.setDeviceId(identity.getDeviceId());
        info.setDeviceName(identity.getName());
        info.setDeviceType(identity.getType());
        if (identity.getLocation() != null) {
            info.setStationId(identity.getLocation().getStationId());
            info.setLocationX(identity.getLocation().getX());
            info.setLocationY(identity.getLocation().getY());
            info.setLocationZ(identity.getLocation().getZ());
        }
        info.setProtocol(protocol);
        info.setCreatedAt(LocalDateTime.now());
        info.setUpdatedAt(LocalDateTime.now());
        deviceInfoService.saveOrUpdate(info);
    }

    @Transactional
    public void updateCurrentStatus(String deviceId, BaseDeviceTwin.Status status, BaseDeviceTwin.Counters counters) {
        DeviceCurrentStatus current = new DeviceCurrentStatus();
        current.setDeviceId(deviceId);
        current.setOperationalState(status.getOperationalState());
        current.setControlMode(status.getControlMode());
        current.setHealthScore(status.getHealthScore());
        current.setUptimeSeconds(status.getUptimeSeconds());
        if (counters != null) {
            current.setTotalProcessed(counters.getTotalProcessed());
            current.setBatchCount(counters.getBatchCount());
            current.setGoodCount(counters.getGoodCount());
            current.setBadCount(counters.getBadCount());
        }
        current.setLastUpdate(LocalDateTime.now());
        currentStatusService.saveOrUpdate(current);
    }

    @Transactional
    public void saveParameters(String deviceId, Map<String, Object> parameters) {
        try {
            String paramsJson = objectMapper.writeValueAsString(parameters);
            DeviceParameters deviceParameters = new DeviceParameters();
            deviceParameters.setDeviceId(deviceId);
            deviceParameters.setParameters(paramsJson);
            deviceParametersService.saveOrUpdate(deviceParameters);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize parameters: {}", e.getMessage());
        }
    }

    @Transactional
    public void saveAlarm(String deviceId, BaseDeviceTwin.Alarm alarm) {
        DeviceAlarm entity = new DeviceAlarm();
        entity.setDeviceId(deviceId);
        entity.setAlarmCode(alarm.getCode());
        entity.setAlarmMessage(alarm.getMessage());
        entity.setSeverity(alarm.getSeverity());
        entity.setTriggerTime(LocalDateTime.parse(alarm.getTimestamp().replace("T", " ").substring(0, 19)));
        alarmService.save(entity);
    }

    @Transactional
    public void saveProductionBatch(ProductionBatch batch) {
        productionBatchService.saveOrUpdate(batch);
    }

    @Transactional
    public void saveQualityRecord(QualityRecord record) {
        qualityRecordService.save(record);
    }

    @Transactional
    public void saveAgvMission(AgvMission mission) {
        agvMissionService.saveOrUpdate(mission);
    }

    @Transactional
    public void saveParameterChangeHistory(String deviceId, String paramName, Object oldValue, Object newValue) {
        ParameterChangeHistory history = new ParameterChangeHistory();
        history.setDeviceId(deviceId);
        history.setParamName(paramName);
        history.setOldValue(oldValue != null ? oldValue.toString() : null);
        history.setNewValue(newValue != null ? newValue.toString() : null);
        history.setChangeTime(LocalDateTime.now());
        parameterChangeHistoryService.save(history);
    }

    @Transactional
    public void saveDeviceOeeHourly(DeviceOeeHourly oee) {
        LambdaQueryWrapper<DeviceOeeHourly> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceOeeHourly::getDeviceId, oee.getDeviceId())
               .eq(DeviceOeeHourly::getStatDate, oee.getStatDate())
               .eq(DeviceOeeHourly::getStatHour, oee.getStatHour());
        
        DeviceOeeHourly existing = deviceOeeHourlyService.getOne(wrapper);
        if (existing != null) {
            oee.setRecordId(existing.getRecordId());
        }
        deviceOeeHourlyService.saveOrUpdate(oee);
    }

    public void writeSensorData(String deviceId, String sensorName, Number value, Instant time) {
        influxWriteService.writeSensorData(deviceId, sensorName, value, time);
    }

    public void writeCounterData(String deviceId, String counterType, long value, Instant time) {
        influxWriteService.writeCounterData(deviceId, counterType, value, time);
    }

    /**
     * 将模拟器全局产量写入单一设备行（通常为码垛机），避免「每个工位各 +1」导致 Dashboard 按产线求和时放大 N 倍。
     */
    @Transactional
    public void syncLineAggregateCountersFromSimulation(
            String deviceId, long totalOutput, long totalPassed, long totalFailed, double oeePercent) {
        if (deviceId == null) {
            return;
        }
        DeviceCurrentStatus row = currentStatusService.getById(deviceId);
        if (row == null) {
            row = new DeviceCurrentStatus();
            row.setDeviceId(deviceId);
            row.setOperationalState("running");
            row.setControlMode("auto");
            row.setHealthScore(95);
        }
        row.setCounterOutput(totalOutput);
        row.setCounterPass(totalPassed);
        row.setCounterFail(totalFailed);
        row.setTotalProcessed(totalOutput);
        row.setOee(Math.round(oeePercent * 10.0) / 10.0);
        row.setLastUpdate(LocalDateTime.now());
        currentStatusService.saveOrUpdate(row);
    }

    /** 将模拟传感器快照写入 MySQL，供产线维度聚合速率、电量等。 */
    @Transactional
    public void syncOperationalSnapshotFromSimulation(String deviceId, Map<String, Object> sensorData) {
        if (deviceId == null || sensorData == null) {
            return;
        }
        DeviceCurrentStatus row = currentStatusService.getById(deviceId);
        if (row == null) {
            row = new DeviceCurrentStatus();
            row.setDeviceId(deviceId);
            row.setCounterOutput(0L);
            row.setCounterPass(0L);
            row.setCounterFail(0L);
            row.setControlMode("auto");
            row.setHealthScore(95);
        }
        Object op = sensorData.get("operationalState");
        if (op != null) {
            row.setOperationalState(op.toString());
        }
        Object st = sensorData.get("status");
        if (st != null) {
            row.setOperationalState(st.toString());
        }
        for (Map.Entry<String, Object> e : sensorData.entrySet()) {
            String k = e.getKey();
            Object v = e.getValue();
            if (!(v instanceof Number)) {
                continue;
            }
            double n = ((Number) v).doubleValue();
            switch (k) {
                case "sensors.speed":
                case "sensor_speed":
                    row.setSensorSpeed(n);
                    break;
                case "sensors.battery":
                    row.setSensorBattery(n);
                    break;
                case "sensors.temperature":
                case "sensor_temperature":
                    row.setSensorTemperature(n);
                    break;
                case "sensors.pressure":
                case "sensor_pressure":
                    row.setSensorPressure(n);
                    break;
                case "oee":
                case "sensor_oee":
                    row.setOee(n);
                    break;
                case "health_score":
                    row.setHealthScore((int) n);
                    break;
                default:
                    break;
            }
        }
        row.setLastUpdate(LocalDateTime.now());
        currentStatusService.saveOrUpdate(row);
    }

    public void writeStatusChange(String deviceId, String fromState, String toState, Instant time) {
        influxWriteService.writeStatusChange(deviceId, fromState, toState, time);
    }

    public void writeParameterChange(String deviceId, String paramName, Object value, Instant time) {
        influxWriteService.writeParameterChange(deviceId, paramName, value, time);
    }

    @Transactional
    public void syncFullTwin(String deviceId, BaseDeviceTwin twin, String protocol) {
        saveOrUpdateDeviceInfo(twin.getIdentity(), protocol);
        updateCurrentStatus(deviceId, twin.getStatus(), twin.getCounters());
        saveParameters(deviceId, twin.getParameters());
    }
}
