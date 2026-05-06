package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SealerTwin extends BaseDeviceTwin {
    private Double temperature;
    private Double currentTemp;
    private Integer sealingSpeed;
    private Double tapeTension;
    private Integer tapeRemaining;
    private Double sealingPressure;
}
