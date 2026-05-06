package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("device_parameters")
public class DeviceParameters {
    @TableId(type = IdType.AUTO)
    private Long paramId;
    private String deviceId;
    private String paramName;
    private String paramValue;
    private String parameters; // 保留JSON字段以兼容旧代码
    private LocalDateTime updateTime;
}
