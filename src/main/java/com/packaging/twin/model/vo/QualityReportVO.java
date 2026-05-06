package com.packaging.twin.model.vo;

import lombok.Data;
import java.util.List;

@Data
public class QualityReportVO {
    private double qualifiedRate;
    private List<DistributionItem> distribution;
    private Details details;

    @Data
    public static class DistributionItem {
        private String label;
        private int value;
        private String color;
    }

    @Data
    public static class Details {
        private long goodCount;
        private long badCount;
        private long pendingCount;
    }
}
