package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("production_plan")
public class ProductionPlan {
    @TableId(type = IdType.AUTO)
    private Long planId;
    private String lineId;
    private LocalDate planDate;
    private String shiftId;
    private Integer plannedOutput;
    private Integer actualOutput;
    private Integer goodOutput;
    private Integer defectOutput;
    private Double completionRate;
    private Integer remaining;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
