package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class AgvTwin extends BaseDeviceTwin {
    private String targetNode;
    private Double speed;
    private Double batteryLevel;
    private Map<String, Double> position;
    private Double obstacleDistance;
}
