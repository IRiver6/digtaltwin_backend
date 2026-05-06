package com.packaging.twin.service.impl;

import com.packaging.twin.device.DeviceEventListener;
import com.packaging.twin.device.DeviceFactory;
import com.packaging.twin.device.PackagingDevice;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.service.DeviceCurrentStatusService;
import com.packaging.twin.service.DeviceInfoService;
import com.packaging.twin.service.DeviceRuntimeTrackerService;
import com.packaging.twin.service.ProductionStatisticsService;
import com.packaging.twin.service.TwinDeviceService;
import com.packaging.twin.service.TwinPersistenceFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PreDestroy;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;


@Slf4j
@Service
@RequiredArgsConstructor
public class TwinDeviceServiceImpl implements TwinDeviceService {

    private final DeviceInfoService deviceInfoService;
    private final DeviceCurrentStatusService currentStatusService;
    private final TwinPersistenceFacade persistenceFacade;
    private final DeviceRuntimeTrackerService runtimeTrackerService;
    private final ProductionStatisticsService productionStatisticsService;
    private final Map<String, PackagingDevice> deviceConnections = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public String registerDevice(DeviceInfo deviceInfo, String protocol) {
        deviceInfo.setProtocol(protocol);
        deviceInfoService.saveOrUpdate(deviceInfo);
        return deviceInfo.getDeviceId();
    }

    @Override
    public BaseDeviceTwin getDeviceTwin(String deviceId) {
        DeviceInfo deviceInfo = deviceInfoService.getById(deviceId);
        if (deviceInfo == null) {
            return null;
        }
        return createTwinFromDeviceInfo(deviceInfo);
    }

    private BaseDeviceTwin createTwinFromDeviceInfo(DeviceInfo deviceInfo) {
        BaseDeviceTwin twin = new BaseDeviceTwin();
        BaseDeviceTwin.Identity identity = new BaseDeviceTwin.Identity();
        identity.setDeviceId(deviceInfo.getDeviceId());
        identity.setName(deviceInfo.getDeviceName());
        identity.setType(deviceInfo.getDeviceType());
        twin.setIdentity(identity);

        BaseDeviceTwin.Status status = new BaseDeviceTwin.Status();
        status.setOperationalState("idle");
        status.setControlMode("auto");
        status.setHealthScore(100);
        twin.setStatus(status);

        return twin;
    }

    @Override
    public void updateDeviceStatus(String deviceId, BaseDeviceTwin.Status status) {
        log.info("Updating device status for {}: {}", deviceId, status.getOperationalState());

        DeviceCurrentStatus oldStatus = currentStatusService.getById(deviceId);
        String oldState = oldStatus != null ? oldStatus.getOperationalState() : null;

        persistenceFacade.updateCurrentStatus(deviceId, status, new BaseDeviceTwin.Counters());

        if (oldState == null || !oldState.equals(status.getOperationalState())) {
            persistenceFacade.writeStatusChange(deviceId, oldState, status.getOperationalState(), Instant.now());
        }
    }

    @Override
    public void updateDeviceParameters(String deviceId, Map<String, Object> params) {
        log.info("Updating device parameters for {}: {}", deviceId, params);
        persistenceFacade.saveParameters(deviceId, params);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            persistenceFacade.writeParameterChange(deviceId, entry.getKey(), entry.getValue(), Instant.now());
        }
    }

    @Override
    @Transactional
    public void syncDeviceTwin(String deviceId, BaseDeviceTwin twin, String protocol) {
        persistenceFacade.syncFullTwin(deviceId, twin, protocol);

        if (twin.getSensors() != null && !twin.getSensors().isEmpty()) {
            for (Map.Entry<String, Object> entry : twin.getSensors().entrySet()) {
                if (entry.getValue() instanceof Number) {
                    persistenceFacade.writeSensorData(deviceId, entry.getKey(), (Number) entry.getValue(), Instant.now());
                }
            }
        }

        if (twin.getStatus() != null) {
            persistenceFacade.writeStatusChange(deviceId, null, twin.getStatus().getOperationalState(), Instant.now());
        }
    }

    @Override
    @Transactional
    public void handleDeviceAlarm(String deviceId, BaseDeviceTwin.Alarm alarm) {
        persistenceFacade.saveAlarm(deviceId, alarm);
    }

    @Override
    public Object createDeviceConnection(String deviceId, Map<String, Object> config) {
        try {
            PackagingDevice device = DeviceFactory.createDevice(config);

            device.addListener(new DeviceEventListener() {
                @Override
                public void onStateChanged(String from, String to) {
                    persistenceFacade.writeStatusChange(deviceId, from, to, Instant.now());
                    runtimeTrackerService.recordStateChange(deviceId, from, to, Instant.now());
                }

                @Override
                public void onAlarm(BaseDeviceTwin.Alarm alarm) {
                    persistenceFacade.saveAlarm(deviceId, alarm);
                }

                @Override
                public void onCycleCompleted(Map<String, Object> data) {
                    BaseDeviceTwin.Counters counters = device.getTwin().getCounters();
                    if (counters != null) {
                        long goodCount = counters.getGoodCount() != null ? counters.getGoodCount() : 0L;
                        long badCount = counters.getBadCount() != null ? counters.getBadCount() : 0L;
                        persistenceFacade.writeCounterData(deviceId, "totalProcessed",
                            counters.getTotalProcessed() != null ? counters.getTotalProcessed() : 0L, Instant.now());
                        persistenceFacade.writeCounterData(deviceId, "goodCount", goodCount, Instant.now());
                        persistenceFacade.writeCounterData(deviceId, "badCount", badCount, Instant.now());
                        productionStatisticsService.recordProduction(deviceId, goodCount, badCount, Instant.now());
                    }
                }

                @Override
                public void onEvent(String eventType, Map<String, Object> data) {
                    if ("sensorUpdate".equals(eventType) && data != null) {
                        for (Map.Entry<String, Object> entry : data.entrySet()) {
                            if (entry.getValue() instanceof Number) {
                                persistenceFacade.writeSensorData(deviceId, entry.getKey(),
                                    (Number) entry.getValue(), Instant.now());
                            }
                        }
                    }
                }
            });

            device.connect();
            deviceConnections.put(deviceId, device);
            log.info("Device {} connected successfully", deviceId);
            return device;
        } catch (Exception e) {
            log.error("Failed to create device connection for {}: {}", deviceId, e.getMessage());
            return null;
        }
    }

    @Override
    public void disconnectDevice(String deviceId) {
        PackagingDevice device = deviceConnections.remove(deviceId);
        if (device != null) {
            try {
                device.disconnect();
                log.info("Device {} disconnected successfully", deviceId);
            } catch (Exception e) {
                log.error("Failed to disconnect device {}: {}", deviceId, e.getMessage());
            }
        } else {
            log.warn("Device {} connection not found", deviceId);
        }
    }

    @PreDestroy
    public void cleanup() {
        log.info("Cleaning up all device connections...");
        for (Map.Entry<String, PackagingDevice> entry : deviceConnections.entrySet()) {
            try {
                entry.getValue().disconnect();
                log.info("Disconnected device: {}", entry.getKey());
            } catch (Exception e) {
                log.error("Failed to disconnect device {}: {}", entry.getKey(), e.getMessage());
            }
        }
        deviceConnections.clear();
    }
}
