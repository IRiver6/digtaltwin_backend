package com.packaging.twin.model.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ProductionLineOverviewVO {
    private String lineId;
    private String lineName;
    private String status;
    private String statusText;
    private long currentOutput;
    private long plannedOutput;
    private long remainingOutput;
    private double efficiency;
    private double qualityRate;
    private double progress;
    private double runningHours;
    private List<Map<String, Object>> stations;
}
