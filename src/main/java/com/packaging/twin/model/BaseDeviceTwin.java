package com.packaging.twin.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class BaseDeviceTwin {
    private Identity identity;
    private Status status;
    private Counters counters;
    private Map<String, Object> parameters = new HashMap<>();
    private Map<String, Object> sensors = new HashMap<>();
    private List<Alarm> alarms = new ArrayList<>();

    @Data
    public static class Identity {
        private String deviceId;
        private String name;
        private String type;
        private Location location;

        @Data
        public static class Location {
            private String stationId;
            private double x;
            private double y;
            private double z;
        }
    }

    @Data
    public static class Status {
        private String operationalState;
        private String controlMode;
        private Integer healthScore;
        private Long uptimeSeconds;
    }

    @Data
    public static class Counters {
        private Long totalProcessed;
        private Integer batchCount;
        private Integer goodCount;
        private Integer badCount;
    }

    @Data
    public static class Alarm {
        private String code;
        private String message;
        private String severity;
        private String timestamp;
    }

    public BaseDeviceTwin() {
        this.identity = new Identity();
        this.status = new Status();
        this.counters = new Counters();
    }
}
