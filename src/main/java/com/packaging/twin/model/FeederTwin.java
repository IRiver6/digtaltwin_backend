package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class FeederTwin extends BaseDeviceTwin {
    private Integer feedRate;
    private Integer hopperCapacity;
    private Integer materialLevel;
    private String materialType;
    private Double feedMotorCurrent;
    private Boolean isEmpty;
}
