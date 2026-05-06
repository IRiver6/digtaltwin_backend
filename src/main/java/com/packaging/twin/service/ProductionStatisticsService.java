package com.packaging.twin.service;

import com.packaging.twin.model.vo.ProductionStats;
import com.packaging.twin.model.vo.QualityDistribution;

import java.time.Instant;

public interface ProductionStatisticsService {

    void recordProduction(String deviceId, long goodCount, long badCount, Instant time);

    ProductionStats getProductionStats(String deviceId, Instant startTime, Instant endTime);

    ProductionStats getLineProductionStats(String lineId, Instant startTime, Instant endTime);

    QualityDistribution getQualityDistribution(String deviceId, Instant startTime, Instant endTime);

    long getTodayTotalOutput();
}
