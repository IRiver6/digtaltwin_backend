package com.packaging.twin.device;

import com.serotonin.modbus4j.ModbusFactory;
import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.exception.ModbusTransportException;
import com.serotonin.modbus4j.ip.IpParameters;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
import com.serotonin.modbus4j.msg.WriteCoilRequest;
import com.serotonin.modbus4j.msg.WriteRegistersRequest;
import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.WeigherTwin;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ModbusWeigherAdapter implements PackagingDevice {
    private final String deviceId;
    private final WeigherTwin twin;
    private ModbusMaster master;
    private final String host;
    private final int port;
    private final int slaveId;
    private final Map<String, RegisterMapping> mappings = new HashMap<>();
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private volatile boolean polling = true;

    static class RegisterMapping {
        int offset;
        int dataType;
        boolean writable;
    }

    public ModbusWeigherAdapter(String deviceId, String host, int port, int slaveId) {
        this.deviceId = deviceId;
        this.host = host;
        this.port = port;
        this.slaveId = slaveId;
        this.twin = new WeigherTwin();
        initTwin();
        initMappings();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("weigher");
        twin.getStatus().setOperationalState("idle");
        twin.setTargetWeight(500.0);
        twin.setTolerance(5.0);
        twin.setCurrentWeight(0.0);
        twin.setUnit("g");
        twin.setIsStable(false);
        twin.getParameters().put("targetWeight", 500.0);
        twin.getParameters().put("tolerance", 5.0);
        twin.getSensors().put("currentWeight", 0.0);
    }

    private void initMappings() {
        RegisterMapping weightMap = new RegisterMapping();
        weightMap.offset = 0x100;
        weightMap.dataType = 0;
        weightMap.writable = false;
        mappings.put("sensors.currentWeight", weightMap);

        RegisterMapping targetMap = new RegisterMapping();
        targetMap.offset = 0x110;
        targetMap.dataType = 0;
        targetMap.writable = true;
        mappings.put("parameters.targetWeight", targetMap);

        RegisterMapping runCoil = new RegisterMapping();
        runCoil.offset = 0x01;
        runCoil.dataType = 1;
        runCoil.writable = true;
        mappings.put("status.operationalState", runCoil);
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
                    float weight = readHoldingFloat(0x100);
                    twin.setCurrentWeight((double) weight);
                    twin.setIsStable(weight > 0);
                    twin.getSensors().put("currentWeight", (double) weight);
                    int total = readHoldingInt(0x120);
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
        if (res.isException()) {
            throw new RuntimeException("Modbus error");
        }
        byte[] bytes = res.getData();
        return Float.intBitsToFloat((bytes[0] & 0xFF) << 24 | (bytes[1] & 0xFF) << 16 |
                (bytes[2] & 0xFF) << 8 | (bytes[3] & 0xFF));
    }

    private int readHoldingInt(int offset) throws ModbusTransportException {
        ReadHoldingRegistersRequest req = new ReadHoldingRegistersRequest(slaveId, offset, 1);
        ReadHoldingRegistersResponse res = (ReadHoldingRegistersResponse) master.send(req);
        if (res.isException()) {
            throw new RuntimeException("Modbus error");
        }
        byte[] bytes = res.getData();
        return ((bytes[0] & 0xFF) << 8) | (bytes[1] & 0xFF);
    }

    private void writeHoldingFloat(int offset, float value) throws Exception {
    int bits = Float.floatToIntBits(value);
    short[] registers = new short[]{
        (short) ((bits >> 16) & 0xFFFF),
        (short) (bits & 0xFFFF)
    };
    WriteRegistersRequest req = new WriteRegistersRequest(slaveId, offset, registers);
    master.send(req);
}


    private void writeCoil(int offset, boolean state) throws Exception {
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
        if ("targetWeight".equals(name)) {
            writeHoldingFloat(0x110, (Float) value);
            twin.setTargetWeight((Double) value);
            twin.getParameters().put("targetWeight", value);
        } else {
            throw new UnsupportedOperationException();
        }
    }

    @Override
    public void clearCounters(String counterType) throws Exception {
        if ("totalProcessed".equals(counterType)) {
            writeHoldingFloat(0x120, 0);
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