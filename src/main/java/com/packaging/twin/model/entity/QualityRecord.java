package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("quality_record")
public class QualityRecord {
    @TableId(type = IdType.AUTO)
    private Long recordId;
    private String lineId;
    private String deviceId;
    private String batchNo;
    private LocalDateTime checkTime;
    private LocalDateTime createTime;
    private String grade;
    private String result;
    private Double weight;
    private String defectType;
    private String operator;
}
