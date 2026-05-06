package com.packaging.twin.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class PalletizerTwin extends BaseDeviceTwin {
    private String patternType;
    private Integer layerCount;
    private Integer itemsPerLayer;
    private Double layerHeight;
    private Integer currentLayer;
    private Integer itemsInCurrentLayer;
    private Double palletLoadHeight;
    private Map<String, Double> palletDimension;
}
