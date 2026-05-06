package com.packaging.twin.service;

import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.entity.DeviceInfo;
import java.util.Map;

public interface TwinDeviceService {
    /**
     * 注册新设备
     * @param deviceInfo 设备基本信息
     * @param protocol 通信协议
     * @return 设备ID
     */
    String registerDevice(DeviceInfo deviceInfo, String protocol);

    /**
     * 获取设备物模型
     * @param deviceId 设备ID
     * @return 设备物模型
     */
    BaseDeviceTwin getDeviceTwin(String deviceId);

    /**
     * 更新设备状态
     * @param deviceId 设备ID
     * @param status 设备状态
     */
    void updateDeviceStatus(String deviceId, BaseDeviceTwin.Status status);

    /**
     * 更新设备参数
     * @param deviceId 设备ID
     * @param params 设备参数
     */
    void updateDeviceParameters(String deviceId, Map<String, Object> params);

    /**
     * 同步设备物模型到数据库
     * @param deviceId 设备ID
     * @param twin 设备物模型
     * @param protocol 通信协议
     */
    void syncDeviceTwin(String deviceId, BaseDeviceTwin twin, String protocol);

    /**
     * 处理设备告警
     * @param deviceId 设备ID
     * @param alarm 告警信息
     */
    void handleDeviceAlarm(String deviceId, BaseDeviceTwin.Alarm alarm);

    /**
     * 创建设备连接
     * @param deviceId 设备ID
     * @param config 设备配置
     * @return 设备连接实例
     */
    Object createDeviceConnection(String deviceId, Map<String, Object> config);

    /**
     * 断开设备连接
     * @param deviceId 设备ID
     */
    void disconnectDevice(String deviceId);
}
