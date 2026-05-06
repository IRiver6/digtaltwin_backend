package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("production_line")
public class ProductionLine {
    @TableId
    private String lineId;
    private String lineName;
    private String lineType;
    private String parentLineId;
    private Integer targetOutput;
    private String shiftId;
    private String status;
    private Integer sortOrder;
    private LocalDateTime updatedAt;
}
