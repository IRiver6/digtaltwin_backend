package com.packaging.twin.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;
/**
 * 设备状态快照类
 * 用于记录和存储特定时间点的设备状态信息
 * 实现了Serializable接口，支持序列化操作
 */
@Data
public class DeviceStateSnapshot implements Serializable {

    // 设备ID，使用Long类型以支持大数值
    private Long deviceId;

    // 设备ID的字符串形式，便于展示和传输
    private String deviceIdStr;

    // 设备名称，用于标识和显示
    private String deviceName;

    // 设备运行状态，通常使用预定义的枚举值表示
    private Integer operationalState;

    // 设备连接状态，通常使用预定义的枚举值表示
    private Integer connectionStatus;

    // 设备健康评分，范围可能在0-100之间
    private Double healthScore;

    // 设备最后心跳时间，用于判断设备是否在线
    private Date lastHeartbeatTime;
}