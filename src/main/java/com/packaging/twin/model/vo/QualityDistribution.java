package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class QualityDistribution {
    private int excellentCount;
    private int goodCount;
    private int badCount;
    private int pendingCount;
}
