package com.packaging.twin.device;

import com.packaging.twin.model.BaseDeviceTwin;

public interface PackagingDevice {
    String getDeviceId();
    BaseDeviceTwin getTwin();
    void start() throws Exception;
    void stop() throws Exception;
    void emergencyStop() throws Exception;
    void reset() throws Exception;
    void setParameter(String name, Object value) throws Exception;
    void clearCounters(String counterType) throws Exception;
    void addListener(DeviceEventListener listener);
    void connect() throws Exception;
    void disconnect() throws Exception;
}
