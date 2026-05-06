package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class ProductionStats {
    private String deviceId;
    private long totalOutput;
    private long goodCount;
    private long badCount;
    private double qualityRate;
}
