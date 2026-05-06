package com.packaging.twin.service;

import com.packaging.twin.model.entity.DeviceOeeHourly;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public interface OeeCalculationService {

    DeviceOeeHourly calculateAndSaveOee(String deviceId, LocalDate date, int hour);

    void calculateOeeForAllDevices(LocalDate date, int hour);

    List<DeviceOeeHourly> getOeeTrend(String deviceId, int hours);

    double getAverageOee(Instant startTime, Instant endTime);
}
