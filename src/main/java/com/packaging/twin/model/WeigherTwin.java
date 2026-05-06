package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WeigherTwin extends BaseDeviceTwin {
    private Double targetWeight;
    private Double tolerance;
    private Double currentWeight;
    private Boolean isStable;
    private String unit;
}
