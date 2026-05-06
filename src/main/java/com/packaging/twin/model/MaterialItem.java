package com.packaging.twin.model;

import lombok.Data;

import java.io.Serializable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class MaterialItem implements Serializable {

    private String materialId;
    private String currentStation;
    private List<String> stationsVisited;
    private Instant entryTime;
    private Instant createTime;
    private double weight;
    private boolean labelQualified;
    private String defectCode;
    private String currentTask;

    public MaterialItem(String materialId, String currentStation, Instant entryTime) {
        this.materialId = materialId;
        this.currentStation = currentStation;
        this.stationsVisited = new ArrayList<>();
        this.stationsVisited.add(currentStation);
        this.entryTime = entryTime;
        this.createTime = entryTime;
        this.labelQualified = true; // 默认初始化为 true，除非视觉检测判定为不合格
        this.defectCode = null;
    }

    public void moveToNextStation(String nextStation, Instant entryTime) {
        this.stationsVisited.add(nextStation);
        this.currentStation = nextStation;
        this.entryTime = entryTime;
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId;
    }

    public String getCurrentStation() {
        return currentStation;
    }

    public void setCurrentStation(String currentStation) {
        this.currentStation = currentStation;
    }

    public List<String> getStationsVisited() {
        return stationsVisited;
    }

    public void setStationsVisited(List<String> stationsVisited) {
        this.stationsVisited = stationsVisited;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Instant entryTime) {
        this.entryTime = entryTime;
    }

    public Instant getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Instant createTime) {
        this.createTime = createTime;
    }
}