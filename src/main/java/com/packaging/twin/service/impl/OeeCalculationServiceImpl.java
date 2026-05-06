package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.mapper.DeviceOeeHourlyMapper;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.entity.DeviceOeeHourly;
import com.packaging.twin.model.vo.DeviceRuntimeStats;
import com.packaging.twin.model.vo.ProductionStats;
import com.packaging.twin.service.DeviceRuntimeTrackerService;
import com.packaging.twin.service.OeeCalculationService;
import com.packaging.twin.service.ProductionStatisticsService;
import com.packaging.twin.service.TwinPersistenceFacade;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OeeCalculationServiceImpl implements OeeCalculationService {

    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceOeeHourlyMapper deviceOeeHourlyMapper;
    private final DeviceRuntimeTrackerService runtimeTrackerService;
    private final ProductionStatisticsService productionStatisticsService;
    private final TwinPersistenceFacade twinPersistenceFacade;

    @Override
    public DeviceOeeHourly calculateAndSaveOee(String deviceId, LocalDate date, int hour) {
        LocalDateTime startDateTime = date.atTime(hour, 0);
        LocalDateTime endDateTime = date.atTime(hour, 59, 59);
        Instant startTime = startDateTime.atZone(ZoneId.systemDefault()).toInstant();
        Instant endTime = endDateTime.atZone(ZoneId.systemDefault()).toInstant();

        DeviceRuntimeStats runtimeStats = runtimeTrackerService.getRuntimeStats(deviceId, startTime, endTime);
        ProductionStats productionStats = productionStatisticsService.getProductionStats(deviceId, startTime, endTime);

        DeviceOeeHourly oee = new DeviceOeeHourly();
        oee.setDeviceId(deviceId);
        oee.setStatDate(date);
        oee.setStatHour(hour);
        oee.setRecordTime(startDateTime);

        long totalSeconds = runtimeStats.getTotalRuntimeSeconds() + runtimeStats.getTotalStopTimeSeconds() 
                + runtimeStats.getTotalIdleTimeSeconds();
        if (totalSeconds > 0) {
            oee.setAvailability((double) runtimeStats.getTotalRuntimeSeconds() / totalSeconds * 100);
            oee.setRunTimeMinutes((int) (runtimeStats.getTotalRuntimeSeconds() / 60));
        } else {
            oee.setAvailability(0.0);
            oee.setRunTimeMinutes(0);
        }

        oee.setQuality((double) productionStats.getGoodCount() / Math.max(1, productionStats.getTotalOutput()) * 100);
        oee.setQualityRate(oee.getQuality());
        oee.setOutputCount(productionStats.getTotalOutput());
        oee.setPassCount(productionStats.getGoodCount());
        oee.setFailCount(productionStats.getBadCount());
        oee.setProcessedCount((int) productionStats.getTotalOutput());

        double performance = calculatePerformance(productionStats);
        oee.setPerformance(performance);

        double availability = oee.getAvailability() != null ? oee.getAvailability() : 0.0;
        double quality = oee.getQuality() != null ? oee.getQuality() : 0.0;
        double oeeValue = availability * performance * quality / 10000;
        oee.setOee(oeeValue);
        oee.setOeeValue(oeeValue);

        twinPersistenceFacade.saveDeviceOeeHourly(oee);
        log.info("Calculated OEE for device {}: availability={}, performance={}, quality={}, oee={}",
                deviceId, oee.getAvailability(), oee.getPerformance(), oee.getQuality(), oee.getOee());

        return oee;
    }

    private double calculatePerformance(ProductionStats stats) {
        long theoreticalOutput = 100;
        long actualOutput = stats.getTotalOutput();
        if (theoreticalOutput > 0) {
            return (double) actualOutput / theoreticalOutput * 100;
        }
        return 100.0;
    }

    @Override
    public void calculateOeeForAllDevices(LocalDate date, int hour) {
        List<DeviceInfo> devices = deviceInfoMapper.selectList(null);
        for (DeviceInfo device : devices) {
            try {
                calculateAndSaveOee(device.getDeviceId(), date, hour);
            } catch (Exception e) {
                log.error("Failed to calculate OEE for device {}", device.getDeviceId(), e);
            }
        }
    }

    @Override
    public List<DeviceOeeHourly> getOeeTrend(String deviceId, int hours) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusHours(hours);

        QueryWrapper<DeviceOeeHourly> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_id", deviceId)
                .ge("record_time", startTime)
                .orderByAsc("record_time");

        return deviceOeeHourlyMapper.selectList(queryWrapper);
    }

    @Override
    public double getAverageOee(Instant startTime, Instant endTime) {
        LocalDateTime startDateTime = LocalDateTime.ofInstant(startTime, ZoneId.systemDefault());
        LocalDateTime endDateTime = LocalDateTime.ofInstant(endTime, ZoneId.systemDefault());

        QueryWrapper<DeviceOeeHourly> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("record_time", startDateTime)
                .le("record_time", endDateTime);

        List<DeviceOeeHourly> records = deviceOeeHourlyMapper.selectList(queryWrapper);
        if (records.isEmpty()) {
            return 0.0;
        }

        return records.stream()
                .filter(r -> r.getOeeValue() != null)
                .mapToDouble(DeviceOeeHourly::getOeeValue)
                .average()
                .orElse(0.0);
    }
}
