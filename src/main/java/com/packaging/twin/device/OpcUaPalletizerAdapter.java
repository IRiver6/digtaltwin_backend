package com.packaging.twin.device;

import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.PalletizerTwin;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.stack.core.types.builtin.*;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UShort;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodRequest;
import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class OpcUaPalletizerAdapter implements PackagingDevice {
    private final String deviceId;
    private final PalletizerTwin twin;
    private OpcUaClient client;
    private String endpointUrl;
    private NodeId stateNode, startMethodNode, resetMethodNode;
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private volatile boolean polling = true;

    public OpcUaPalletizerAdapter(String deviceId, String endpointUrl) {
        this.deviceId = deviceId;
        this.endpointUrl = endpointUrl;
        this.twin = new PalletizerTwin();
        initTwin();
        initNodes();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("palletizer");
        twin.getStatus().setOperationalState("idle");
        twin.setPatternType("interlocking");
        twin.setLayerCount(5);
        twin.setItemsPerLayer(8);
        twin.setLayerHeight(250.0);
        Map<String, Double> dim = new HashMap<>();
        dim.put("length", 1200.0);
        dim.put("width", 1000.0);
        twin.setPalletDimension(dim);
        twin.setCurrentLayer(3);
        twin.setItemsInCurrentLayer(6);
        twin.setPalletLoadHeight(750.0);
    }

    private void initNodes() {
        stateNode = new NodeId(UShort.valueOf(2), "Palletizer1/State");
        startMethodNode = new NodeId(UShort.valueOf(2), "Palletizer1/Methods/StartPalletizing");
        resetMethodNode = new NodeId(UShort.valueOf(2), "Palletizer1/Methods/ResetPattern");
    }

    @Override
    public void connect() throws Exception {
        client = OpcUaClient.create(endpointUrl);
        client.connect().get();
        startPolling();
    }

    private void startPolling() {
        new Thread(() -> {
            while (polling) {
                try {
                    DataValue value = client.readValue(0.0, TimestampsToReturn.Neither, stateNode).get();
                    String state = value.getValue().getValue().toString();
                    String mappedState = mapState(state);
                    if (!mappedState.equals(twin.getStatus().getOperationalState())) {
                        String oldState = twin.getStatus().getOperationalState();
                        twin.getStatus().setOperationalState(mappedState);
                        for (DeviceEventListener listener : listeners) {
                            listener.onStateChanged(oldState, mappedState);
                        }
                    }
                    Thread.sleep(500);
                } catch (Exception e) {
                    log.error("Polling error: {}", e.getMessage());
                }
            }
        }).start();
    }

    private String mapState(String opcState) {
        if ("RUNNING".equals(opcState)) {
            return "running";
        }
        if ("IDLE".equals(opcState)) {
            return "idle";
        }
        if ("FAULT".equals(opcState)) {
            return "fault";
        }
        return "stopped";
    }

    public void startPalletizing() throws Exception {
        Variant[] inputs = new Variant[0];
        CallMethodRequest request = new CallMethodRequest(
                new NodeId(UShort.valueOf(2), "Palletizer1"), startMethodNode, inputs
        );
        CallMethodResult result = client.call(request).get();
        if (result.getStatusCode().isGood()) {
            for (DeviceEventListener listener : listeners) {
                listener.onEvent("StartPalletizing", new HashMap<>());
            }
        }
    }

    public void resetPattern() throws Exception {
        Variant[] inputs = new Variant[0];
        CallMethodRequest request = new CallMethodRequest(
                new NodeId(UShort.valueOf(2), "Palletizer1"), resetMethodNode, inputs
        );
        CallMethodResult result = client.call(request).get();
        if (result.getStatusCode().isGood()) {
            for (DeviceEventListener listener : listeners) {
                listener.onEvent("ResetPattern", new HashMap<>());
            }
        }
    }

    @Override
    public void start() throws Exception {
        // 修改：将 Variant 包装在 DataValue 中
        DataValue value = new DataValue(new Variant("START"));
        client.writeValue(stateNode, value).get();
        twin.getStatus().setOperationalState("running");
    }

    @Override
    public void stop() throws Exception {
        // 修改：将 Variant 包装在 DataValue 中
        DataValue value = new DataValue(new Variant("STOP"));
        client.writeValue(stateNode, value).get();
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void emergencyStop() throws Exception {
        // 修改：将 Variant 包装在 DataValue 中
        DataValue value = new DataValue(new Variant("EMERGENCY_STOP"));
        client.writeValue(stateNode, value).get();
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void reset() throws Exception {
        // 修改：将 Variant 包装在 DataValue 中
        DataValue value = new DataValue(new Variant("RESET"));
        client.writeValue(stateNode, value).get();
        twin.getStatus().setOperationalState("idle");
    }

    @Override
    public void setParameter(String name, Object value) throws Exception {
        NodeId paramNode = new NodeId(UShort.valueOf(2), "Palletizer1/Parameters/" + name);
        DataValue dataValue = new DataValue(new Variant(value));
        client.writeValue(paramNode, dataValue).get();
        if ("patternType".equals(name)) {
            twin.setPatternType((String) value);
        } else if ("layerCount".equals(name)) {
            twin.setLayerCount((Integer) value);
        } else if ("itemsPerLayer".equals(name)) {
            twin.setItemsPerLayer((Integer) value);
        } else if ("layerHeight".equals(name)) {
            twin.setLayerHeight(((Number) value).doubleValue());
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
        if (client != null) {
            client.disconnect().thenAccept(r -> {
                log.info("Disconnected from OPC UA server");
            });
        }
    }
}


//package com.packaging.twin.device;
//
//import com.packaging.twin.model.BaseDeviceTwin;
//import com.packaging.twin.model.PalletizerTwin;
//import lombok.extern.slf4j.Slf4j;
//import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
//import org.eclipse.milo.opcua.stack.core.types.builtin.*;
//import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UShort;
//import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
//import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodRequest;
//import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodResult;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//@Slf4j
//public class OpcUaPalletizerAdapter implements PackagingDevice {
//    private final String deviceId;
//    private final BaseDeviceTwin twin;
//    private OpcUaClient client;
//    private String endpointUrl;
//    private NodeId stateNode, startMethodNode, resetMethodNode;
//    private final List<DeviceEventListener> listeners = new ArrayList<>();
//    private volatile boolean polling = true;
//
//    public OpcUaPalletizerAdapter(String deviceId, String endpointUrl) {
//        this.deviceId = deviceId;
//        this.endpointUrl = endpointUrl;
//        this.twin = new PalletizerTwin();
//        initTwin();
//        initNodes();
//    }
//
//    private void initTwin() {
//        BaseDeviceTwin.Identity id = twin.getIdentity();
//        id.setDeviceId(deviceId);
//        id.setType("palletizer");
//        twin.getStatus().setOperationalState("idle");
//        twin.getParameters().put("patternType", "interlocking");
//        twin.getParameters().put("layerCount", 5);
//        twin.getParameters().put("itemsPerLayer", 8);
//        twin.getParameters().put("layerHeight", 250);
//        twin.getParameters().put("palletDimension", Map.of("length", 1200, "width", 1000));
//        twin.getSensors().put("currentLayer", 3);
//        twin.getSensors().put("itemsInCurrentLayer", 6);
//        twin.getSensors().put("palletLoadHeight", 750);
//        twin.getSensors().put("positionAccuracy", 2.1);
//    }
//
//    private void initNodes() {
//        stateNode = new NodeId(UShort.valueOf(2), "Palletizer1/State");
//        startMethodNode = new NodeId(UShort.valueOf(2), "Palletizer1/Methods/StartPalletizing");
//        resetMethodNode = new NodeId(UShort.valueOf(2), "Palletizer1/Methods/ResetPattern");
//    }
//
//    @Override
//    public void connect() throws Exception {
//        client = OpcUaClient.create(endpointUrl);
//        client.connect().get();
//        startPolling();
//    }
//
//    private void startPolling() {
//        new Thread(() -> {
//            while (polling) {
//                try {
//                    DataValue value = client.readValue(0.0, TimestampsToReturn.Neither, stateNode).get();
//                    String state = value.getValue().getValue().toString();
//                    String mappedState = mapState(state);
//                    if (!mappedState.equals(twin.getStatus().getOperationalState())) {
//                        String oldState = twin.getStatus().getOperationalState();
//                        twin.getStatus().setOperationalState(mappedState);
//                        for (DeviceEventListener listener : listeners) {
//                            listener.onStateChanged(oldState, mappedState);
//                        }
//                    }
//                    Thread.sleep(500);
//                } catch (Exception e) {
//                    log.error("Polling error: {}", e.getMessage());
//                }
//            }
//        }).start();
//    }
//
//    private String mapState(String opcState) {
//        if ("RUNNING".equals(opcState)) {
//            return "running";
//        }
//        if ("IDLE".equals(opcState)) {
//            return "idle";
//        }
//        if ("FAULT".equals(opcState)) {
//            return "fault";
//        }
//        return "stopped";
//    }
//
//    public void startPalletizing() throws Exception {
//        Variant[] inputs = {};
//        CallMethodRequest request = new CallMethodRequest(
//                new NodeId(UShort.valueOf(2), "Palletizer1"), startMethodNode, inputs
//        );
//        CallMethodResult result = client.call(request).get();
//        if (result.getStatusCode().isGood()) {
//            for (DeviceEventListener listener : listeners) {
//                listener.onEvent("StartPalletizing", Map.of());
//            }
//        }
//    }
//
//    public void resetPattern() throws Exception {
//        Variant[] inputs = {};
//        CallMethodRequest request = new CallMethodRequest(
//                new NodeId(UShort.valueOf(2), "Palletizer1"), resetMethodNode, inputs
//        );
//        CallMethodResult result = client.call(request).get();
//        if (result.getStatusCode().isGood()) {
//            for (DeviceEventListener listener : listeners) {
//                listener.onEvent("ResetPattern", Map.of());
//            }
//        }
//    }
//
//    @Override
//    public void start() throws Exception {
//        client.writeValue(stateNode, Variant.of("START")).get();
//
//        twin.getStatus().setOperationalState("running");
//    }
//
//    @Override
//    public void stop() throws Exception {
//        client.writeValue(stateNode, Variant.of("STOP")).get();
//        twin.getStatus().setOperationalState("stopped");
//    }
//
//    @Override
//    public void emergencyStop() throws Exception {
//        client.writeValue(stateNode, Variant.of("EMERGENCY_STOP")).get();
//        twin.getStatus().setOperationalState("stopped");
//    }
//
//    @Override
//    public void reset() throws Exception {
//        client.writeValue(stateNode, Variant.of("RESET")).get();
//        twin.getStatus().setOperationalState("idle");
//    }
//
//    @Override
//    public void setParameter(String name, Object value) throws Exception {
//        NodeId paramNode = new NodeId(UShort.valueOf(2), "Palletizer1/Parameters/" + name);
//        Variant v = new Variant(value);
//        client.writeValue(paramNode, v).get();
//        twin.getParameters().put(name, value);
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
//        if (client != null) {
//            client.disconnect().thenAccept(r -> {
//                log.info("Disconnected from OPC UA server");
//            });
//        }
//    }
//}
