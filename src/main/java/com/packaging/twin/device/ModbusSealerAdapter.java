package com.packaging.twin.device;

import com.serotonin.modbus4j.ModbusFactory;
import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.exception.ModbusTransportException;
import com.serotonin.modbus4j.ip.IpParameters;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
import com.serotonin.modbus4j.msg.WriteCoilRequest;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.SealerTwin;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ModbusSealerAdapter implements PackagingDevice {
    private final String deviceId;
    private final SealerTwin twin;
    private ModbusMaster master;
    private final String host;
    private final int port;
    private final int slaveId;
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private volatile boolean polling = true;

    public ModbusSealerAdapter(String deviceId, String host, int port, int slaveId) {
        this.deviceId = deviceId;
        this.host = host;
        this.port = port;
        this.slaveId = slaveId;
        this.twin = new SealerTwin();
        initTwin();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("sealer");
        twin.getStatus().setOperationalState("idle");
        twin.setTemperature(180.0);
        twin.setCurrentTemp(179.2);
        twin.setSealingSpeed(25);
        twin.setTapeTension(3.5);
        twin.setTapeRemaining(120);
        twin.setSealingPressure(0.45);
    }

    @Override
    public void connect() throws Exception {
        IpParameters ipParams = new IpParameters();
        ipParams.setHost(host);
        ipParams.setPort(port);
        ModbusFactory factory = new ModbusFactory();
        master = factory.createTcpMaster(ipParams, true);
        master.setTimeout(2000);
        master.setRetries(1);
        master.init();
        startPolling();
    }

    private void startPolling() {
        new Thread(() -> {
            while (polling) {
                try {
                    float currentTemp = readHoldingFloat(0x100);
                    twin.setCurrentTemp((double) currentTemp);
                    int tapeRemaining = readHoldingInt(0x102);
                    twin.setTapeRemaining(tapeRemaining);
                    float sealingPressure = readHoldingFloat(0x104);
                    twin.setSealingPressure((double) sealingPressure);
                    int total = readHoldingInt(0x110);
                    twin.getCounters().setTotalProcessed((long) total);
                    notifyListeners();
                    Thread.sleep(200);
                } catch (Exception e) {
                    log.error("Polling error: {}", e.getMessage());
                }
            }
        }).start();
    }

    private float readHoldingFloat(int offset) throws ModbusTransportException {
        ReadHoldingRegistersRequest req = new ReadHoldingRegistersRequest(slaveId, offset, 2);
        ReadHoldingRegistersResponse res = (ReadHoldingRegistersResponse) master.send(req);
        if (res.isException()) throw new RuntimeException("Modbus error");
        byte[] bytes = res.getData();
        return Float.intBitsToFloat((bytes[0] & 0xFF) << 24 | (bytes[1] & 0xFF) << 16 |
                (bytes[2] & 0xFF) << 8 | (bytes[3] & 0xFF));
    }

    private int readHoldingInt(int offset) throws ModbusTransportException {
        ReadHoldingRegistersRequest req = new ReadHoldingRegistersRequest(slaveId, offset, 1);
        ReadHoldingRegistersResponse res = (ReadHoldingRegistersResponse) master.send(req);
        if (res.isException()) throw new RuntimeException("Modbus error");
        byte[] bytes = res.getData();
        // 从字节数组中解析16位整数值
        return ((bytes[0] & 0xFF) << 8) | (bytes[1] & 0xFF);
    }

    private void writeCoil(int offset, boolean state) throws Exception {
        // 修改：使用正确的 WriteCoilRequest 类
        WriteCoilRequest req = new WriteCoilRequest(slaveId, offset, state);
        master.send(req);
    }

    @Override
    public void start() throws Exception {
        writeCoil(0x01, true);
        twin.getStatus().setOperationalState("running");
    }

    @Override
    public void stop() throws Exception {
        writeCoil(0x01, false);
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void emergencyStop() throws Exception {
        writeCoil(0x02, true);
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void reset() throws Exception {
        writeCoil(0x03, true);
        twin.getStatus().setOperationalState("idle");
    }

    @Override
    public void setParameter(String name, Object value) throws Exception {
        if ("temperature".equals(name)) {
            twin.setTemperature(((Number) value).doubleValue());
        } else if ("sealingSpeed".equals(name)) {
            twin.setSealingSpeed((Integer) value);
        } else if ("tapeTension".equals(name)) {
            twin.setTapeTension(((Number) value).doubleValue());
        } else {
            throw new UnsupportedOperationException();
        }
    }

    @Override
    public void clearCounters(String counterType) throws Exception {
        if ("totalProcessed".equals(counterType)) {
            twin.getCounters().setTotalProcessed(0L);
        }
    }

    @Override
    public void addListener(DeviceEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public String getDeviceId() {
        return deviceId;
    }

    @Override
    public BaseDeviceTwin getTwin() {
        return twin;
    }

    @Override
    public void disconnect() {
        polling = false;
        if (master != null) {
            master.destroy();
        }
    }

    private void notifyListeners() {
        for (DeviceEventListener listener : listeners) {
            listener.onEvent("sensorUpdate", twin.getSensors());
        }
    }
}


//package com.packaging.twin.device;
//
//import com.serotonin.modbus4j.ModbusFactory;
//import com.serotonin.modbus4j.ModbusMaster;
//import com.serotonin.modbus4j.exception.ModbusTransportException;
//import com.serotonin.modbus4j.ip.IpParameters;
//import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
//import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
//import com.serotonin.modbus4j.msg.WriteCoilRequest;
//import com.packaging.twin.model.BaseDeviceTwin;
//import com.packaging.twin.model.SealerTwin;
//import lombok.extern.slf4j.Slf4j;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Slf4j
//public class ModbusSealerAdapter implements PackagingDevice {
//    private final String deviceId;
//    private final BaseDeviceTwin twin;
//    private ModbusMaster master;
//    private final String host;
//    private final int port;
//    private final int slaveId;
//    private final List<DeviceEventListener> listeners = new ArrayList<>();
//    private volatile boolean polling = true;
//
//    public ModbusSealerAdapter(String deviceId, String host, int port, int slaveId) {
//        this.deviceId = deviceId;
//        this.host = host;
//        this.port = port;
//        this.slaveId = slaveId;
//        this.twin = new SealerTwin();
//        initTwin();
//    }
//
//    private void initTwin() {
//        BaseDeviceTwin.Identity id = twin.getIdentity();
//        id.setDeviceId(deviceId);
//        id.setType("sealer");
//        twin.getStatus().setOperationalState("idle");
//        twin.getParameters().put("temperature", 180);
//        twin.getParameters().put("sealingSpeed", 25);
//        twin.getParameters().put("tapeTension", 3.5);
//        twin.getParameters().put("knifeInterval", 500);
//        twin.getSensors().put("currentTemp", 179.2);
//        twin.getSensors().put("tapeRemaining", 120);
//        twin.getSensors().put("sealingPressure", 0.45);
//    }
//
//    @Override
//    public void connect() throws Exception {
//        IpParameters ipParams = new IpParameters();
//        ipParams.setHost(host);
//        ipParams.setPort(port);
//        ModbusFactory factory = new ModbusFactory();
//        master = factory.createTcpMaster(ipParams, true);
//        master.setTimeout(2000);
//        master.setRetries(1);
//        master.init();
//        startPolling();
//    }
//
//    private void startPolling() {
//        new Thread(() -> {
//            while (polling) {
//                try {
//                    float currentTemp = readHoldingFloat(0x100);
//                    twin.getSensors().put("currentTemp", currentTemp);
//                    int tapeRemaining = readHoldingInt(0x102);
//                    twin.getSensors().put("tapeRemaining", tapeRemaining);
//                    float sealingPressure = readHoldingFloat(0x104);
//                    twin.getSensors().put("sealingPressure", sealingPressure);
//                    int total = readHoldingInt(0x110);
//                    twin.getCounters().setTotalProcessed((long) total);
//                    notifyListeners();
//                    Thread.sleep(200);
//                } catch (Exception e) {
//                    log.error("Polling error: {}", e.getMessage());
//                }
//            }
//        }).start();
//    }
//
//    private float readHoldingFloat(int offset) throws ModbusTransportException {
//        ReadHoldingRegistersRequest req = new ReadHoldingRegistersRequest(slaveId, offset, 2);
//        ReadHoldingRegistersResponse res = (ReadHoldingRegistersResponse) master.send(req);
//        if (res.isException()) throw new RuntimeException("Modbus error");
//        byte[] bytes = res.getData();
//        return Float.intBitsToFloat((bytes[0] & 0xFF) << 24 | (bytes[1] & 0xFF) << 16 |
//                (bytes[2] & 0xFF) << 8 | (bytes[3] & 0xFF));
//    }
//
//    private int readHoldingInt(int offset) throws ModbusTransportException {
//        ReadHoldingRegistersRequest req = new ReadHoldingRegistersRequest(slaveId, offset, 1);
//        ReadHoldingRegistersResponse res = (ReadHoldingRegistersResponse) master.send(req);
//        return res.getRegisterValue(0);
//    }
//
//    private void writeCoil(int offset, boolean state) throws Exception {
//        com.infiniteautomation.modbus4j.msg.WriteCoilRequest req = new com.infiniteautomation.modbus4j.msg.WriteCoilRequest(slaveId, offset, state);
//        master.send(req);
//    }
//
//    @Override
//    public void start() throws Exception {
//        writeCoil(0x01, true);
//        twin.getStatus().setOperationalState("running");
//    }
//
//    @Override
//    public void stop() throws Exception {
//        writeCoil(0x01, false);
//        twin.getStatus().setOperationalState("stopped");
//    }
//
//    @Override
//    public void emergencyStop() throws Exception {
//        writeCoil(0x02, true);
//        twin.getStatus().setOperationalState("stopped");
//    }
//
//    @Override
//    public void reset() throws Exception {
//        writeCoil(0x03, true);
//        twin.getStatus().setOperationalState("idle");
//    }
//
//    @Override
//    public void setParameter(String name, Object value) throws Exception {
//        if ("temperature".equals(name)) {
//            twin.getParameters().put(name, value);
//        } else if ("sealingSpeed".equals(name)) {
//            twin.getParameters().put(name, value);
//        } else {
//            throw new UnsupportedOperationException();
//        }
//    }
//
//    @Override
//    public void clearCounters(String counterType) throws Exception {
//        if ("totalProcessed".equals(counterType)) {
//            twin.getCounters().setTotalProcessed(0L);
//        }
//    }
//
//    @Override
//    public void addListener(DeviceEventListener listener) {
//        listeners.add(listener);
//    }
//
//    @Override
//    public String getDeviceId() {
//        return deviceId;
//    }
//
//    @Override
//    public BaseDeviceTwin getTwin() {
//        return twin;
//    }
//
//    @Override
//    public void disconnect() {
//        polling = false;
//        if (master != null) {
//            master.destroy();
//        }
//    }
//
//    private void notifyListeners() {
//        for (DeviceEventListener listener : listeners) {
//            listener.onEvent("sensorUpdate", twin.getSensors());
//        }
//    }
//}
