package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("agv_mission")
public class AgvMission {
    @TableId(type = IdType.AUTO)
    private Long missionId;
    private String agvId;
    private String missionType;
    private String fromStation;
    private String toStation;
    private String targetNode;
    private Double cargoWeight;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createdAt;
}
