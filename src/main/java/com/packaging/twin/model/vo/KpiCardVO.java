package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class KpiCardVO {
    private String id;
    private String icon;
    private String value;
    private String label;
    private String color;
    private String status;
    private double trend;
    private String sparkline;
}
