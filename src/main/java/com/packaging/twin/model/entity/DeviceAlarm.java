package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_alarms")
public class DeviceAlarm {
    @TableId(type = IdType.AUTO)
    private Long alarmId;
    private String deviceId;
    private String alarmCode;
    private String alarmMessage;
    private String severity;
    private LocalDateTime triggerTime;
    private LocalDateTime resolvedTime;
}
