package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ConveyorTwin extends BaseDeviceTwin {
    private Double speed;
    private String direction;
    private Double beltTension;
    private Double motorCurrent;
    private Double encoderDistance;
    private Boolean objectDetected;
}
