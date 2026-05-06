package com.packaging.twin.service.impl;

import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.vo.ProductionStats;
import com.packaging.twin.model.vo.QualityDistribution;
import com.packaging.twin.service.ProductionStatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductionStatisticsServiceImpl implements ProductionStatisticsService {

    private static class ProductionCounter {
        String deviceId;
        long totalProcessed;
        long goodCount;
        long badCount;
        Map<Integer, Long> hourlyOutput = new HashMap<>();
    }

    private final Map<String, ProductionCounter> counterMap = new ConcurrentHashMap<>();
    private final DeviceInfoMapper deviceInfoMapper;

    @Override
    public void recordProduction(String deviceId, long goodCount, long badCount, Instant time) {
        ProductionCounter counter = counterMap.computeIfAbsent(deviceId, k -> {
            ProductionCounter newCounter = new ProductionCounter();
            newCounter.deviceId = deviceId;
            return newCounter;
        });

        long total = goodCount + badCount;
        counter.totalProcessed += total;
        counter.goodCount += goodCount;
        counter.badCount += badCount;

        LocalDateTime localTime = LocalDateTime.ofInstant(time, ZoneId.systemDefault());
        int hour = localTime.getHour();
        counter.hourlyOutput.merge(hour, total, Long::sum);

        log.debug("Device {} recorded production: good={}, bad={}", deviceId, goodCount, badCount);
    }

    @Override
    public ProductionStats getProductionStats(String deviceId, Instant startTime, Instant endTime) {
        ProductionCounter counter = counterMap.get(deviceId);
        if (counter == null) {
            counter = new ProductionCounter();
            counter.deviceId = deviceId;
        }

        ProductionStats stats = new ProductionStats();
        stats.setDeviceId(deviceId);
        stats.setTotalOutput(counter.totalProcessed);
        stats.setGoodCount(counter.goodCount);
        stats.setBadCount(counter.badCount);

        if (counter.totalProcessed > 0) {
            stats.setQualityRate((double) counter.goodCount / counter.totalProcessed * 100);
        }

        return stats;
    }

    @Override
    public ProductionStats getLineProductionStats(String lineId, Instant startTime, Instant endTime) {
        List<DeviceInfo> devices = deviceInfoMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<DeviceInfo>()
                        .eq("line_id", lineId)
        );

        ProductionStats stats = new ProductionStats();
        long totalOutput = 0;
        long totalGood = 0;
        long totalBad = 0;

        for (DeviceInfo device : devices) {
            ProductionStats deviceStats = getProductionStats(device.getDeviceId(), startTime, endTime);
            totalOutput += deviceStats.getTotalOutput();
            totalGood += deviceStats.getGoodCount();
            totalBad += deviceStats.getBadCount();
        }

        stats.setDeviceId(lineId);
        stats.setTotalOutput(totalOutput);
        stats.setGoodCount(totalGood);
        stats.setBadCount(totalBad);

        if (totalOutput > 0) {
            stats.setQualityRate((double) totalGood / totalOutput * 100);
        }

        return stats;
    }

    @Override
    public QualityDistribution getQualityDistribution(String deviceId, Instant startTime, Instant endTime) {
        QualityDistribution distribution = new QualityDistribution();
        ProductionCounter counter = counterMap.get(deviceId);

        if (counter != null) {
            distribution.setGoodCount((int) counter.goodCount);
            distribution.setBadCount((int) counter.badCount);
        }

        return distribution;
    }

    @Override
    public long getTodayTotalOutput() {
        return counterMap.values().stream()
                .mapToLong(c -> c.totalProcessed)
                .sum();
    }
}
