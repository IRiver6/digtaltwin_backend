package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("parameter_change_history")
public class ParameterChangeHistory {
    @TableId(type = IdType.AUTO)
    private Long changeId;
    private String deviceId;
    private String paramName;
    private String oldValue;
    private String newValue;
    private LocalDateTime changeTime;
}
