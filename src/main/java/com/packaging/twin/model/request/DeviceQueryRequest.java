package com.packaging.twin.model.request;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeviceQueryRequest implements Serializable {

    private String deviceId;

    private String deviceName;

    private String deviceType;

    private String stationId;

    private String protocol;

    private String lineId;

    private Integer pageNum;

    private Integer pageSize;
}