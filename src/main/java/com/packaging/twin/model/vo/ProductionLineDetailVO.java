package com.packaging.twin.model.vo;

import lombok.Data;

@Data
public class ProductionLineDetailVO {
    private String id;
    private String name;
    private String subtitle;
    private String icon;
    private String iconClass;
    private String speed;
    private String output;
    private String status;
    private int load;
}
