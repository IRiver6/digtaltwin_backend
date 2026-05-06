package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class VisionTwin extends BaseDeviceTwin {
    private String inspectionType;
    private Double thresholdPass;
    private Integer exposureTime;
    private Integer illuminationLevel;
    private String lastResult;
    private String defectCode;
    private Double confidence;
}
