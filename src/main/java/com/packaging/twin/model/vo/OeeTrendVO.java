package com.packaging.twin.model.vo;

import lombok.Data;
import java.util.List;

@Data
public class OeeTrendVO {
    private List<String> labels;
    private List<Double> data;
}
