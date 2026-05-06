package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_current_status")
public class DeviceCurrentStatus {
    @TableId
    private String deviceId;
    private String operationalState;
    private String controlMode;
    private Integer healthScore;
    private Long uptimeSeconds;
    private Long totalProcessed;
    private Integer batchCount;
    private Integer goodCount;
    private Integer badCount;
    private Double sensorBattery;
    private Double sensorSpeed;
    private Double positionX;
    private Double positionY;
    private Double obstacleDistance;
    private Long counterOutput;
    private Long counterPass;
    private Long counterFail;
    private String connectionStatus;
    private Double oee;
    private Double sensorTemperature;
    private Double sensorPressure;
    private LocalDateTime updateTime;
    private LocalDateTime lastUpdate;
}
