package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("device_oee_hourly")
public class DeviceOeeHourly {
    @TableId(type = IdType.AUTO)
    private Long recordId;
    private String deviceId;
    private LocalDate statDate;
    private Integer statHour;
    private LocalDateTime recordTime;
    private Double availability;
    private Double performance;
    private Double qualityRate;
    private Double quality;
    private Double oee;
    private Double oeeValue;
    private Integer runTimeMinutes;
    private Integer stopTimeMinutes;
    private Integer processedCount;
    private Long outputCount;
    private Long passCount;
    private Long failCount;
    private String operationalState;
}
