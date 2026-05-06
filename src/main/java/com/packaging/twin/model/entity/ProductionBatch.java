package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("production_batch")
public class ProductionBatch {
    @TableId
    private String batchId;
    private String lineId;
    private String materialId;
    private Long planId;
    private String batchName;
    private String batchStatus;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer plannedQty;
    private Integer actualQty;
    private Integer goodQty;
    private Integer badQty;
    private Long totalOutput;
    private Long passOutput;
    private Long failOutput;
}
