package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class AlarmVO {
    private Long id;
    private String deviceId;
    private String deviceName;
    private String alarmReason;
    private String alarmTime;
    private String level;
}
