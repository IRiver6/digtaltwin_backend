package com.packaging.twin.model.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeviceUpdateRequest implements Serializable {

    private String deviceId;

    private String deviceName;

    private String deviceType;

    private String stationId;

    private Double locationX;

    private Double locationY;

    private Double locationZ;

    private String protocol;

    private String lineId;
}