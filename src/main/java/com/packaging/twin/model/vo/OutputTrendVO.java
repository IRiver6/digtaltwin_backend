package com.packaging.twin.model.vo;

import lombok.Data;
import java.util.List;

@Data
public class OutputTrendVO {
    private List<String> labels;
    private List<Series> series;

    @Data
    public static class Series {
        private String name;
        private List<Long> data;
        private String color;
    }
}
