package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class RobotTwin extends BaseDeviceTwin {
    private Map<String, Double> pickPosition;
    private Map<String, Double> placePosition;
    private Integer speed;
    private Map<String, Double> jointAngles;
    private String gripperStatus;
}
