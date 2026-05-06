package com.packaging.twin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.mapper.ProductionLineMapper;
import com.packaging.twin.mapper.ProductionPlanMapper;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.entity.ProductionLine;
import com.packaging.twin.model.entity.ProductionPlan;
import com.packaging.twin.model.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    private final DeviceAlarmMapper deviceAlarmMapper;
    private final ProductionLineMapper productionLineMapper;
    private final ProductionPlanMapper productionPlanMapper;
    private final ProductionStatisticsService productionStatisticsService;
    private final OeeCalculationService oeeCalculationService;

    public Map<String, Object> getTodayDashboard() {
        Map<String, Object> dashboard = new HashMap<>();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        List<DeviceAlarm> todayAlarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
        );

        int alarmCount = todayAlarms.size();
        int criticalCount = (int) todayAlarms.stream()
                .filter(a -> "alarm".equals(a.getSeverity()))
                .count();
        int warningCount = (int) todayAlarms.stream()
                .filter(a -> "warning".equals(a.getSeverity()))
                .count();

        List<DeviceInfo> allDevices = deviceInfoMapper.selectList(null);
        int totalDevices = allDevices.size();

        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
        int runningCount = (int) allStatuses.stream()
                .filter(s -> "running".equals(s.getOperationalState()))
                .count();

        dashboard.put("todayDate", LocalDate.now().toString());
        dashboard.put("alarmCount", alarmCount);
        dashboard.put("criticalCount", criticalCount);
        dashboard.put("warningCount", warningCount);
        dashboard.put("totalDevices", totalDevices);
        dashboard.put("runningDevices", runningCount);
        dashboard.put("idleDevices", totalDevices - runningCount);

        long totalOutput = allStatuses.stream()
                .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                .sum();
        dashboard.put("todayOutput", totalOutput);

        double avgOee = allStatuses.stream()
                .filter(s -> s.getOee() != null)
                .mapToDouble(DeviceCurrentStatus::getOee)
                .average()
                .orElse(0);
        dashboard.put("avgOee", Math.round(avgOee * 10.0) / 10.0);

        return dashboard;
    }

    public List<Map<String, Object>> getProductionLinesStatus() {
        List<ProductionLine> lines = productionLineMapper.selectList(null);
        List<Map<String, Object>> result = new ArrayList<>();

        for (ProductionLine line : lines) {
            Map<String, Object> lineStatus = new HashMap<>();
            lineStatus.put("id", line.getLineId());
            lineStatus.put("name", line.getLineName());
            lineStatus.put("status", line.getStatus() != null ? line.getStatus() : "unknown");

            List<DeviceInfo> lineDevices = deviceInfoMapper.selectList(
                    new QueryWrapper<DeviceInfo>().eq("line_id", line.getLineId())
            );

            List<DeviceCurrentStatus> lineStatuses = new ArrayList<>();
            for (DeviceInfo device : lineDevices) {
                DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                        new QueryWrapper<DeviceCurrentStatus>()
                                .eq("device_id", device.getDeviceId())
                                .last("LIMIT 1")
                );
                if (status != null) {
                    lineStatuses.add(status);
                }
            }

            int runningCount = (int) lineStatuses.stream()
                    .filter(s -> "running".equals(s.getOperationalState()))
                    .count();
            lineStatus.put("runningCount", runningCount);
            lineStatus.put("totalDevices", lineDevices.size());

            long output = lineStatuses.stream()
                    .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                    .sum();
            lineStatus.put("output", output);

            double avgSpeed = lineStatuses.stream()
                    .filter(s -> s.getSensorSpeed() != null)
                    .mapToDouble(DeviceCurrentStatus::getSensorSpeed)
                    .average()
                    .orElse(0);
            lineStatus.put("speed", Math.round(avgSpeed * 10.0) / 10.0);

            result.add(lineStatus);
        }

        return result;
    }

    public List<DeviceAlarm> getTodayAlarms() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        return deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
                        .orderByDesc("trigger_time")
                        .last("LIMIT 50")
        );
    }

    public List<DeviceAlarm> getCurrentAlarms() {
        return deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .isNull("resolved_time")
                        .orderByDesc("trigger_time")
                        .last("LIMIT 20")
        );
    }

    public Map<String, Object> getProductionLineOverview() {
        Map<String, Object> overview = new HashMap<>();

        List<ProductionLine> lines = productionLineMapper.selectList(null);
        List<Map<String, Object>> lineList = new ArrayList<>();

        for (ProductionLine line : lines) {
            Map<String, Object> lineData = new HashMap<>();
            lineData.put("id", line.getLineId());
            lineData.put("name", line.getLineName());
            lineData.put("status", line.getStatus() != null ? line.getStatus() : "unknown");

            List<DeviceInfo> lineDevices = deviceInfoMapper.selectList(
                    new QueryWrapper<DeviceInfo>().eq("line_id", line.getLineId())
            );
            lineData.put("deviceCount", lineDevices.size());

            List<DeviceCurrentStatus> statuses = new ArrayList<>();
            for (DeviceInfo device : lineDevices) {
                DeviceCurrentStatus status = deviceCurrentStatusMapper.selectOne(
                        new QueryWrapper<DeviceCurrentStatus>()
                                .eq("device_id", device.getDeviceId())
                                .last("LIMIT 1")
                );
                if (status != null) {
                    statuses.add(status);
                }
            }

            long output = statuses.stream()
                    .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                    .sum();
            lineData.put("output", output);

            double oee = statuses.stream()
                    .filter(s -> s.getOee() != null)
                    .mapToDouble(DeviceCurrentStatus::getOee)
                    .average()
                    .orElse(0);
            lineData.put("oee", Math.round(oee * 10.0) / 10.0);

            lineList.add(lineData);
        }

        overview.put("lines", lineList);
        overview.put("totalLines", lines.size());
        return overview;
    }

    public List<Map<String, Object>> getDeviceEfficiencyRanking() {
        return getDeviceEfficiencyRanking(10);
    }

    public List<Map<String, Object>> getDeviceEfficiencyRanking(int topN) {
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        Map<String, DeviceCurrentStatus> latestStatusMap = new HashMap<>();
        for (DeviceCurrentStatus status : allStatuses) {
            DeviceCurrentStatus existing = latestStatusMap.get(status.getDeviceId());
            if (existing == null || (status.getUpdateTime() != null &&
                    existing.getUpdateTime() != null &&
                    status.getUpdateTime().isAfter(existing.getUpdateTime()))) {
                latestStatusMap.put(status.getDeviceId(), status);
            }
        }

        return latestStatusMap.values().stream()
                .filter(s -> s.getOee() != null)
                .sorted(Comparator.comparingDouble(DeviceCurrentStatus::getOee).reversed())
                .limit(topN)
                .map(s -> {
                    Map<String, Object> rankItem = new HashMap<>();
                    rankItem.put("deviceId", s.getDeviceId());
                    DeviceInfo device = deviceInfoMapper.selectById(s.getDeviceId());
                    if (device != null) {
                        rankItem.put("deviceName", device.getDeviceName());
                        rankItem.put("deviceType", device.getDeviceType());
                    }
                    rankItem.put("oee", Math.round(s.getOee() * 10.0) / 10.0);
                    rankItem.put("status", s.getOperationalState());
                    return rankItem;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Object> getBottomStats() {
        Map<String, Object> stats = new HashMap<>();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        List<DeviceAlarm> todayAlarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
        );

        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        long totalOutput = allStatuses.stream()
                .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                .sum();

        long passCount = allStatuses.stream()
                .mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0)
                .sum();

        long failCount = allStatuses.stream()
                .mapToLong(s -> s.getCounterFail() != null ? s.getCounterFail() : 0)
                .sum();

        double qualityRate = totalOutput > 0 ? (double) passCount / totalOutput * 100 : 0;

        stats.put("totalOutput", totalOutput);
        stats.put("passCount", passCount);
        stats.put("failCount", failCount);
        stats.put("qualityRate", Math.round(qualityRate * 10.0) / 10.0);
        stats.put("alarmCount", todayAlarms.size());
        stats.put("alarmResolved", todayAlarms.stream().filter(a -> a.getResolvedTime() != null).count());

        return stats;
    }

    public TodayDashboardVO getTodayDashboardVO() {
        TodayDashboardVO vo = new TodayDashboardVO();

        List<ProductionLine> lines = productionLineMapper.selectList(null);
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
        List<DeviceAlarm> todayAlarms = getTodayAlarms();

        long totalOutput = allStatuses.stream()
                .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                .sum();
        long goodCount = allStatuses.stream()
                .mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0)
                .sum();
        long badCount = allStatuses.stream()
                .mapToLong(s -> s.getCounterFail() != null ? s.getCounterFail() : 0)
                .sum();

        double avgOee = allStatuses.stream()
                .filter(s -> s.getOee() != null)
                .mapToDouble(DeviceCurrentStatus::getOee)
                .average()
                .orElse(0);

        // 从 ProductionPlan 表读取今日计划数据
        QueryWrapper<ProductionPlan> planQuery = new QueryWrapper<>();
        planQuery.eq("plan_date", LocalDate.now());
        List<ProductionPlan> todayPlans = productionPlanMapper.selectList(planQuery);

        long planOutput = todayPlans.stream().mapToLong(plan -> plan.getPlannedOutput() != null ? plan.getPlannedOutput() : 0).sum();

        // 如果 ProductionPlan 没有数据，则回退到 ProductionLine.targetOutput
        if (planOutput <= 0) {
            planOutput = lines.stream().mapToLong(line -> line.getTargetOutput() != null ? line.getTargetOutput() : 0).sum();
        }

        long remaining = Math.max(planOutput - totalOutput, 0);
        double completion = planOutput > 0 ? (double) totalOutput / planOutput * 100 : 0;
        double qualityRate = totalOutput > 0 ? (double) goodCount / totalOutput * 100 : 0;

        vo.setTotalLineOutput(totalOutput);
        vo.setTotalPlanCompletion(Math.round(completion * 10.0) / 10.0);
        vo.setTotalOee(Math.round(avgOee * 10.0) / 10.0);
        vo.setTotalQualityRate(Math.round(qualityRate * 10.0) / 10.0);
        vo.setPendingAlarmCount((int) todayAlarms.stream().filter(a -> a.getResolvedTime() == null).count());
        vo.setGoodCount(goodCount);
        vo.setBadCount(badCount);
        vo.setPendingQualityCount(Math.max(totalOutput - goodCount - badCount, 0));
        vo.setTodayPlanOutput(planOutput);
        vo.setTodayActualOutput(totalOutput);
        vo.setTodayRemainingOutput(remaining);

        return vo;
    }

/**
 * 获取所有生产线状态信息VO对象列表
 * 该方法从数据库中查询生产线信息、设备状态信息，并计算各生产线的各项指标
 *
 * @return 包含所有生产线状态信息的VO对象列表
 */
    public List<ProductionLineStatusVO> getProductionLinesStatusVO() {
    // 查询所有生产线信息
        List<ProductionLine> lines = productionLineMapper.selectList(null);
    // 查询所有设备的当前状态信息
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
    // 初始化结果列表
        List<ProductionLineStatusVO> result = new ArrayList<>();

    // 遍历每条生产线
        for (ProductionLine line : lines) {
        // 创建生产线状态VO对象
            ProductionLineStatusVO vo = new ProductionLineStatusVO();
        // 设置生产线ID和名称
            vo.setLineId(line.getLineId());
            vo.setLineName(line.getLineName());
        // 设置生产线状态，如果状态为空则默认为"idle"
            vo.setStatus(line.getStatus() != null ? line.getStatus() : "idle");
        // 设置状态文本，将状态转换为中文描述
           // vo.setStatusText("running".equals(line.getStatus()) ? "运行中" : "待命中");
        // 获取计划产量，如果为空则默认为0
            long plannedOutput = line.getTargetOutput() != null ? line.getTargetOutput() : 0;
        // 查询属于该生产线的所有设备信息
            List<DeviceInfo> devices = deviceInfoMapper.selectList(new QueryWrapper<DeviceInfo>().eq("line_id", line.getLineId()));
        // 提取设备ID集合
            Set<String> deviceIds = devices.stream().map(DeviceInfo::getDeviceId).collect(Collectors.toSet());
        // 筛选出属于该生产线的设备状态信息
            List<DeviceCurrentStatus> lineStatuses = allStatuses.stream().filter(s -> deviceIds.contains(s.getDeviceId())).collect(Collectors.toList());
        // 计算当前总产量
            long currentOutput = lineStatuses.stream().mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0).sum();
        // 计算合格品数量
            long pass = lineStatuses.stream().mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0).sum();
        // 设置各项指标到VO对象
            vo.setPlannedOutput(plannedOutput);
            vo.setCurrentOutput(currentOutput);
            vo.setRemainingOutput(Math.max(plannedOutput - currentOutput, 0)); // 剩余产量，最小为0
            vo.setProgress(plannedOutput > 0 ? Math.min((double) currentOutput / plannedOutput * 100, 100) : 0); // 完成进度，最大为100%
            vo.setOee(lineStatuses.stream().filter(s -> s.getOee() != null).mapToDouble(DeviceCurrentStatus::getOee).average().orElse(0)); // 设备综合效率
            vo.setQualityRate(currentOutput > 0 ? (double) pass / currentOutput * 100 : 0); // 质量合格率
            vo.setRunningHours(lineStatuses.stream().mapToLong(s -> s.getUptimeSeconds() != null ? s.getUptimeSeconds() : 0).sum() / 3600.0); // 运行时间（小时）
        // 将VO对象添加到结果列表
            result.add(vo);
        }

    // 返回结果列表
        return result;
    }

    public List<AlarmVO> getTodayAlarmsVO(int limit) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        List<DeviceAlarm> alarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
                        .orderByDesc("trigger_time")
                        .last("LIMIT " + limit)
        );

        return alarms.stream().map(alarm -> {
            AlarmVO vo = new AlarmVO();
            vo.setId(alarm.getAlarmId());
            vo.setDeviceId(alarm.getDeviceId());
            DeviceInfo device = deviceInfoMapper.selectById(alarm.getDeviceId());
            vo.setDeviceName(device != null ? device.getDeviceName() : alarm.getDeviceId());
            vo.setAlarmReason(alarm.getAlarmMessage());
            vo.setAlarmTime(alarm.getTriggerTime() != null ? alarm.getTriggerTime().toString() : "");
            vo.setLevel(alarm.getSeverity());
            return vo;
        }).collect(Collectors.toList());
    }

    public List<ProductionLineOverviewVO> getProductionLineOverviewVO() {
        List<ProductionLine> lines = productionLineMapper.selectList(null);
        List<ProductionLineOverviewVO> result = new ArrayList<>();

        for (ProductionLine line : lines) {
            ProductionLineOverviewVO vo = new ProductionLineOverviewVO();
            vo.setLineId(line.getLineId());
            vo.setLineName(line.getLineName());
            vo.setStatus(line.getStatus() != null ? line.getStatus() : "idle");
            vo.setStatusText("running".equals(line.getStatus()) ? "运行中" : "待命中");

            List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
            List<DeviceInfo> devices = deviceInfoMapper.selectList(new QueryWrapper<DeviceInfo>().eq("line_id", line.getLineId()));
            Set<String> deviceIds = devices.stream().map(DeviceInfo::getDeviceId).collect(Collectors.toSet());
            List<DeviceCurrentStatus> lineStatuses = allStatuses.stream().filter(s -> deviceIds.contains(s.getDeviceId())).collect(Collectors.toList());
            long output = lineStatuses.stream().mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0).sum();
            long pass = lineStatuses.stream().mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0).sum();
            long fail = lineStatuses.stream().mapToLong(s -> s.getCounterFail() != null ? s.getCounterFail() : 0).sum();
            long planned = line.getTargetOutput() != null ? line.getTargetOutput() : 0;

            double avgOee = lineStatuses.stream()
                    .filter(s -> s.getOee() != null)
                    .mapToDouble(DeviceCurrentStatus::getOee)
                    .average()
                    .orElse(0);

            vo.setCurrentOutput(output);
            vo.setPlannedOutput(planned);
            vo.setRemainingOutput(Math.max(planned - output, 0));
            vo.setProgress(planned > 0 ? Math.min((double) output / planned * 100, 100) : 0);
            vo.setEfficiency(Math.round(avgOee * 10.0) / 10.0);
            vo.setQualityRate(output > 0 ? Math.round((double) pass / output * 1000.0) / 10.0 : 0);
            vo.setRunningHours(lineStatuses.stream().mapToLong(s -> s.getUptimeSeconds() != null ? s.getUptimeSeconds() : 0).sum() / 3600.0);

            List<Map<String, Object>> stations = new ArrayList<>();
            Map<String, Object> station = new HashMap<>();
            station.put("name", "原料");
            station.put("icon", "📥");
            station.put("status", "normal");
            stations.add(station);
            vo.setStations(stations);

            result.add(vo);
        }

        return result;
    }

    public List<DeviceEfficiencyRankingVO> getDeviceEfficiencyRankingVO(int topN) {
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        Map<String, DeviceCurrentStatus> latestStatusMap = new HashMap<>();
        for (DeviceCurrentStatus status : allStatuses) {
            DeviceCurrentStatus existing = latestStatusMap.get(status.getDeviceId());
            if (existing == null || (status.getUpdateTime() != null &&
                    existing.getUpdateTime() != null &&
                    status.getUpdateTime().isAfter(existing.getUpdateTime()))) {
                latestStatusMap.put(status.getDeviceId(), status);
            }
        }

        return latestStatusMap.values().stream()
                .filter(s -> s.getOee() != null)
                .sorted(Comparator.comparingDouble(DeviceCurrentStatus::getOee).reversed())
                .limit(topN)
                .map(s -> {
                    DeviceEfficiencyRankingVO vo = new DeviceEfficiencyRankingVO();
                    DeviceInfo device = deviceInfoMapper.selectById(s.getDeviceId());
                    vo.setName(device != null ? device.getDeviceName() : s.getDeviceId());
                    vo.setEfficiency(Math.round(s.getOee() * 10.0) / 10.0);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    public List<BottomStatsVO> getBottomStatsVO(String type) {
        List<BottomStatsVO> stats = new ArrayList<>();

        List<DeviceAlarm> todayAlarms = getTodayAlarms();
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        long totalOutput = allStatuses.stream()
                .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                .sum();

        double avgOee = allStatuses.stream()
                .filter(s -> s.getOee() != null)
                .mapToDouble(DeviceCurrentStatus::getOee)
                .average()
                .orElse(0);

        long passCount = allStatuses.stream()
                .mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0)
                .sum();

        double qualityRate = totalOutput > 0 ? (double) passCount / totalOutput * 100 : 0;

        BottomStatsVO outputStat = new BottomStatsVO();
        outputStat.setId("output");
        outputStat.setValue(totalOutput);
        outputStat.setLabel("今日产量 箱");
        outputStat.setColor("#ff9500");
        stats.add(outputStat);

        BottomStatsVO oeeStat = new BottomStatsVO();
        oeeStat.setId("oee");
        oeeStat.setValue(Math.round(avgOee * 10.0) / 10.0);
        oeeStat.setLabel("平均OEE %");
        oeeStat.setColor("#00b578");
        stats.add(oeeStat);

        BottomStatsVO qualityStat = new BottomStatsVO();
        qualityStat.setId("quality");
        qualityStat.setValue(Math.round(qualityRate * 10.0) / 10.0);
        qualityStat.setLabel("合格率 %");
        qualityStat.setColor("#1890ff");
        stats.add(qualityStat);

        BottomStatsVO alarmStat = new BottomStatsVO();
        alarmStat.setId("alarm");
        alarmStat.setValue(todayAlarms.size());
        alarmStat.setLabel("今日告警");
        alarmStat.setColor("#ff4d4f");
        stats.add(alarmStat);

        BottomStatsVO agvStat = new BottomStatsVO();
        agvStat.setId("agv");
        // 从数据库获取AGV类型设备数量
        List<DeviceInfo> allDevices = deviceInfoMapper.selectList(null);
        long agvCount = allDevices.stream()
                .filter(d -> "agv".equalsIgnoreCase(d.getDeviceType()) || 
                           (d.getDeviceId() != null && d.getDeviceId().toLowerCase().startsWith("agv")))
                .count();
        agvStat.setValue(agvCount > 0 ? agvCount : 6); // 如果没有AGV设备，默认显示6台
        agvStat.setLabel("AGV运行");
        agvStat.setColor("#00a854");
        stats.add(agvStat);

        return stats;
    }
}