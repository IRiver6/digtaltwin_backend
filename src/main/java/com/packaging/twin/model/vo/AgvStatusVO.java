package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class AgvStatusVO {
    private String id;
    private String name;
    private int battery;
    private String status;
    private String task;
}
