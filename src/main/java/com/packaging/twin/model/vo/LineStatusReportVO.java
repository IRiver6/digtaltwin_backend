package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class LineStatusReportVO {
    private String name;
    private String status;
    private String output;
    private double oee;
    private double quality;
    private double runtime;
    private double trend;
}
