package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_info")
public class DeviceInfo {
    @TableId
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
