package com.packaging.twin.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DeviceVO implements Serializable {

    private String deviceId;

    private String deviceName;

    private String deviceType;

    private String stationId;

    private Double locationX;

    private Double locationY;

    private Double locationZ;

    private String protocol;

    private String modelPath;

    private String lineId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}