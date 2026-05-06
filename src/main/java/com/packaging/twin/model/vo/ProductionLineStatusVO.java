package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class ProductionLineStatusVO {
    private String lineId;
    private String lineName;
    private String status;
    private double progress;
    private long currentOutput;
    private long plannedOutput;
    private long remainingOutput;
    private double oee;
    private double qualityRate;
    private double runningHours;
}
