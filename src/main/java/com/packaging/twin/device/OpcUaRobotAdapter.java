package com.packaging.twin.device;

import com.packaging.twin.model.BaseDeviceTwin;
import com.packaging.twin.model.RobotTwin;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.milo.opcua.sdk.client.OpcUaClient;
import org.eclipse.milo.opcua.sdk.client.api.subscriptions.UaMonitoredItem;
import org.eclipse.milo.opcua.sdk.client.api.subscriptions.UaSubscription;
import org.eclipse.milo.opcua.stack.core.AttributeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.*;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UInteger;
import org.eclipse.milo.opcua.stack.core.types.builtin.unsigned.UShort;
import org.eclipse.milo.opcua.stack.core.types.enumerated.MonitoringMode;
import org.eclipse.milo.opcua.stack.core.types.enumerated.TimestampsToReturn;
import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodRequest;
import org.eclipse.milo.opcua.stack.core.types.structured.CallMethodResult;
import org.eclipse.milo.opcua.stack.core.types.structured.MonitoredItemCreateRequest;
import org.eclipse.milo.opcua.stack.core.types.structured.MonitoringParameters;
import org.eclipse.milo.opcua.stack.core.types.structured.ReadValueId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class OpcUaRobotAdapter implements PackagingDevice {
    private final String deviceId;
    private final RobotTwin twin;
    private OpcUaClient client;
    private String endpointUrl;
    private NodeId stateNode, pickMethodNode, placeMethodNode;
    private final List<DeviceEventListener> listeners = new ArrayList<>();
    private volatile boolean polling = true;

    public OpcUaRobotAdapter(String deviceId, String endpointUrl) {
        this.deviceId = deviceId;
        this.endpointUrl = endpointUrl;
        this.twin = new RobotTwin();
        initTwin();
        initNodes();
    }

    private void initTwin() {
        BaseDeviceTwin.Identity id = twin.getIdentity();
        id.setDeviceId(deviceId);
        id.setType("robot");
        twin.getStatus().setOperationalState("idle");
        Map<String, Double> pickPos = new HashMap<>();
        pickPos.put("x", 100.0);
        pickPos.put("y", 200.0);
        pickPos.put("z", 50.0);
        twin.setPickPosition(pickPos);
        twin.getParameters().put("pickPosition", pickPos);
        Map<String, Double> placePos = new HashMap<>();
        placePos.put("x", 300.0);
        placePos.put("y", 200.0);
        placePos.put("z", 50.0);
        twin.setPlacePosition(placePos);
        twin.getParameters().put("placePosition", placePos);
        twin.setSpeed(80);
        twin.getParameters().put("speed", 80);
        Map<String, Double> jointAngles = new HashMap<>();
        jointAngles.put("j1", 0.0);
        jointAngles.put("j2", 0.0);
        jointAngles.put("j3", 0.0);
        jointAngles.put("j4", 0.0);
        jointAngles.put("j5", 0.0);
        jointAngles.put("j6", 0.0);
        twin.setJointAngles(jointAngles);
        twin.setGripperStatus("closed");
    }

    private void initNodes() {
        stateNode = new NodeId(UShort.valueOf(2), "Robot1/State");
        pickMethodNode = new NodeId(UShort.valueOf(2), "Robot1/Methods/Pick");
        placeMethodNode = new NodeId(UShort.valueOf(2), "Robot1/Methods/Place");
    }

    @Override
    public void connect() throws Exception {
        client = OpcUaClient.create(endpointUrl);
        client.connect().get();
        startPolling();
        setupSubscriptions();
    }

    private void startPolling() {
        new Thread(() -> {
            while (polling) {
                try {
                    CompletableFuture<DataValue> future = client.readValue(0.0, TimestampsToReturn.Neither, stateNode);
                    DataValue value = future.get();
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

    private void setupSubscriptions() throws Exception {
        UaSubscription subscription = client.getSubscriptionManager().createSubscription(100.0).get();
        ReadValueId readValueId = new ReadValueId(
                stateNode,
                AttributeId.Value.uid(),
                null,
                QualifiedName.NULL_VALUE
        );
        MonitoringParameters parameters = new MonitoringParameters(
                UInteger.valueOf(1),
                100.0,
                null,
                UInteger.valueOf(10),
                true
        );
        MonitoredItemCreateRequest request = new MonitoredItemCreateRequest(
                readValueId,
                MonitoringMode.Reporting,
                parameters
        );
        List<UaMonitoredItem> items = subscription.createMonitoredItems(
                TimestampsToReturn.Both,
                java.util.Collections.singletonList(request)
        ).get();
        for (UaMonitoredItem item : items) {
            if (item.getStatusCode().isGood()) {
                item.setValueConsumer((item1, value) -> {
                    try {
                        String state = value.getValue().getValue().toString();
                        String mappedState = mapState(state);
                        if (!mappedState.equals(twin.getStatus().getOperationalState())) {
                            String oldState = twin.getStatus().getOperationalState();
                            twin.getStatus().setOperationalState(mappedState);
                            for (DeviceEventListener listener : listeners) {
                                listener.onStateChanged(oldState, mappedState);
                            }
                        }
                    } catch (Exception e) {
                        log.error("Subscription error: {}", e.getMessage());
                    }
                });
            }
        }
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

    public void pick(double x, double y, double z) throws Exception {
        Variant[] inputs = {new Variant(x), new Variant(y), new Variant(z)};
        CallMethodRequest request = new CallMethodRequest(
                new NodeId(UShort.valueOf(2), "Robot1"), pickMethodNode, inputs
        );
        CompletableFuture<CallMethodResult> future = client.call(request);
        CallMethodResult result = future.get();
        if (result.getStatusCode().isGood()) {
            Map<String, Object> data = new HashMap<>();
            data.put("x", x);
            data.put("y", y);
            data.put("z", z);
            for (DeviceEventListener listener : listeners) {
                listener.onEvent("PickCompleted", data);
            }
        }
    }

    public void place(double x, double y, double z) throws Exception {
        Variant[] inputs = {new Variant(x), new Variant(y), new Variant(z)};
        CallMethodRequest request = new CallMethodRequest(
                new NodeId(UShort.valueOf(2), "Robot1"), placeMethodNode, inputs
        );
        CompletableFuture<CallMethodResult> future = client.call(request);
        CallMethodResult result = future.get();
        if (result.getStatusCode().isGood()) {
            Map<String, Object> data = new HashMap<>();
            data.put("x", x);
            data.put("y", y);
            data.put("z", z);
            for (DeviceEventListener listener : listeners) {
                listener.onEvent("PlaceCompleted", data);
            }
        }
    }

    @Override
    public void start() throws Exception {
        DataValue value = new DataValue(new Variant("START"));
        CompletableFuture<StatusCode> future = client.writeValue(stateNode, value);
        future.get();
        twin.getStatus().setOperationalState("running");
    }

    @Override
    public void stop() throws Exception {
        DataValue value = new DataValue(new Variant("STOP"));
        CompletableFuture<StatusCode> future = client.writeValue(stateNode, value);
        future.get();
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void emergencyStop() throws Exception {
        DataValue value = new DataValue(new Variant("EMERGENCY_STOP"));
        CompletableFuture<StatusCode> future = client.writeValue(stateNode, value);
        future.get();
        twin.getStatus().setOperationalState("stopped");
    }

    @Override
    public void reset() throws Exception {
        DataValue value = new DataValue(new Variant("RESET"));
        CompletableFuture<StatusCode> future = client.writeValue(stateNode, value);
        future.get();
        twin.getStatus().setOperationalState("idle");
    }

    @Override
    public void setParameter(String name, Object value) throws Exception {
        NodeId paramNode = new NodeId(UShort.valueOf(2), "Robot1/Parameters/" + name);
        DataValue dataValue = new DataValue(new Variant(value));
        CompletableFuture<StatusCode> future = client.writeValue(paramNode, dataValue);
        future.get();
        if ("speed".equals(name)) {
            twin.setSpeed((Integer) value);
            twin.getParameters().put("speed", value);
        }
    }

    @Override
    public void clearCounters(String counterType) throws Exception {
        if ("totalPicks".equals(counterType)) {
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