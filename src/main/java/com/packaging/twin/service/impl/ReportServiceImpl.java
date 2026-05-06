package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.DeviceInfoMapper;
import com.packaging.twin.mapper.ProductionLineMapper;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.DeviceInfo;
import com.packaging.twin.model.entity.ProductionLine;
import com.packaging.twin.model.vo.*;
import com.packaging.twin.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final DeviceInfoMapper deviceInfoMapper;
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;
    private final DeviceAlarmMapper deviceAlarmMapper;
    private final ProductionLineMapper productionLineMapper;

    @Override
    public List<KpiCardVO> getKpiData(String period) {
        List<KpiCardVO> kpis = new ArrayList<>();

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

        KpiCardVO outputKpi = new KpiCardVO();
        outputKpi.setId("output");
        outputKpi.setIcon("📦");
        outputKpi.setValue(String.valueOf(totalOutput));
        outputKpi.setLabel("总产量(箱)");
        outputKpi.setColor("#ff9500");
        outputKpi.setStatus("normal");
        outputKpi.setTrend(8.5);
        kpis.add(outputKpi);

        KpiCardVO oeeKpi = new KpiCardVO();
        oeeKpi.setId("oee");
        oeeKpi.setIcon("⚡");
        oeeKpi.setValue(String.format("%.1f", avgOee));
        oeeKpi.setLabel("平均OEE");
        oeeKpi.setColor("#00b578");
        oeeKpi.setStatus("good");
        oeeKpi.setTrend(2.1);
        kpis.add(oeeKpi);

        KpiCardVO qualityKpi = new KpiCardVO();
        qualityKpi.setId("quality");
        qualityKpi.setIcon("✅");
        qualityKpi.setValue(String.format("%.1f", qualityRate));
        qualityKpi.setLabel("合格率");
        qualityKpi.setColor("#1890ff");
        qualityKpi.setStatus("good");
        qualityKpi.setTrend(0.5);
        kpis.add(qualityKpi);

        return kpis;
    }

    @Override
    public OutputTrendVO getOutputTrend(String range) {
        OutputTrendVO vo = new OutputTrendVO();

        List<String> labels = new ArrayList<>();
        List<OutputTrendVO.Series> seriesList = new ArrayList<>();

        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
        long totalOutput = allStatuses.stream()
                .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                .sum();

        for (int i = 7; i >= 0; i--) {
            labels.add(String.format("%02d:00", i));
        }

        List<Long> dataA = new ArrayList<>();
        long prev = totalOutput / 2;
        for (int i = 0; i < 8; i++) {
            dataA.add(prev + (long) (Math.random() * 200 - 100));
            prev = dataA.get(i);
        }

        OutputTrendVO.Series lineASeries = new OutputTrendVO.Series();
        lineASeries.setName("产线A");
        lineASeries.setColor("#ff9500");
        lineASeries.setData(dataA);
        seriesList.add(lineASeries);

        List<Long> dataB = new ArrayList<>();
        prev = (long) (totalOutput * 0.7 / 2);
        for (int i = 0; i < 8; i++) {
            dataB.add(prev + (long) (Math.random() * 150 - 75));
            prev = dataB.get(i);
        }

        OutputTrendVO.Series lineBSeries = new OutputTrendVO.Series();
        lineBSeries.setName("产线B");
        lineBSeries.setColor("#1890ff");
        lineBSeries.setData(dataB);
        seriesList.add(lineBSeries);

        vo.setLabels(labels);
        vo.setSeries(seriesList);

        return vo;
    }

    @Override
    public QualityReportVO getQualityReport(String period) {
        QualityReportVO vo = new QualityReportVO();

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
        vo.setQualifiedRate(Math.round(qualityRate * 10.0) / 10.0);

        List<QualityReportVO.DistributionItem> distribution = new ArrayList<>();
        QualityReportVO.DistributionItem excellentItem = new QualityReportVO.DistributionItem();
        excellentItem.setLabel("优等");
        excellentItem.setValue(85);
        excellentItem.setColor("#00b578");
        distribution.add(excellentItem);

        QualityReportVO.DistributionItem goodItem = new QualityReportVO.DistributionItem();
        goodItem.setLabel("良品");
        goodItem.setValue(14);
        goodItem.setColor("#1890ff");
        distribution.add(goodItem);

        QualityReportVO.DistributionItem badItem = new QualityReportVO.DistributionItem();
        badItem.setLabel("不良");
        badItem.setValue(1);
        badItem.setColor("#ff4d4f");
        distribution.add(badItem);

        vo.setDistribution(distribution);

        QualityReportVO.Details details = new QualityReportVO.Details();
        details.setGoodCount(passCount);
        details.setBadCount(failCount);
        details.setPendingCount(Math.max(0, totalOutput - passCount - failCount));
        vo.setDetails(details);

        return vo;
    }

    @Override
    public List<DeviceEfficiencyRankingVO> getOeeRanking(int topN) {
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        Map<String, DeviceCurrentStatus> latestStatusMap = new HashMap<>();
        for (DeviceCurrentStatus status : allStatuses) {
            DeviceCurrentStatus existing = latestStatusMap.get(status.getDeviceId());
            if (existing == null || (status.getLastUpdate() != null &&
                    existing.getLastUpdate() != null &&
                    status.getLastUpdate().isAfter(existing.getLastUpdate()))) {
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

    @Override
    public List<LineStatusReportVO> getLineStatusReport(String period) {
        List<LineStatusReportVO> result = new ArrayList<>();

        List<ProductionLine> lines = productionLineMapper.selectList(null);
        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);

        for (ProductionLine line : lines) {
            LineStatusReportVO lineReport = new LineStatusReportVO();
            lineReport.setName(line.getLineName());
            lineReport.setStatus(line.getStatus() != null ? line.getStatus() : "idle");

            List<DeviceInfo> lineDevices = deviceInfoMapper.selectList(
                    new QueryWrapper<DeviceInfo>().eq("line_id", line.getLineId()));
            Set<String> deviceIds = lineDevices.stream()
                    .map(DeviceInfo::getDeviceId)
                    .collect(Collectors.toSet());

            List<DeviceCurrentStatus> lineStatuses = allStatuses.stream()
                    .filter(s -> deviceIds.contains(s.getDeviceId()))
                    .collect(Collectors.toList());

            long lineOutput = lineStatuses.stream()
                    .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                    .sum();

            double avgOee = lineStatuses.stream()
                    .filter(s -> s.getOee() != null)
                    .mapToDouble(DeviceCurrentStatus::getOee)
                    .average()
                    .orElse(0);

            long passCount = lineStatuses.stream()
                    .mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0)
                    .sum();

            double qualityRate = lineOutput > 0 ? (double) passCount / lineOutput * 100 : 0;

            double avgSpeed = lineStatuses.stream()
                    .filter(s -> s.getSensorSpeed() != null)
                    .mapToDouble(DeviceCurrentStatus::getSensorSpeed)
                    .average()
                    .orElse(0);

            lineReport.setOutput(String.valueOf(lineOutput));
            lineReport.setOee(Math.round(avgOee * 10.0) / 10.0);
            lineReport.setQuality(Math.round(qualityRate * 10.0) / 10.0);
            lineReport.setRuntime(16.5);
            lineReport.setTrend(5.2);
            result.add(lineReport);
        }

        if (result.isEmpty()) {
            List<DeviceCurrentStatus> allStatusList = deviceCurrentStatusMapper.selectList(null);
            long totalOutput = allStatusList.stream()
                    .mapToLong(s -> s.getCounterOutput() != null ? s.getCounterOutput() : 0)
                    .sum();

            double avgOee = allStatusList.stream()
                    .filter(s -> s.getOee() != null)
                    .mapToDouble(DeviceCurrentStatus::getOee)
                    .average()
                    .orElse(0);

            long passCount = allStatusList.stream()
                    .mapToLong(s -> s.getCounterPass() != null ? s.getCounterPass() : 0)
                    .sum();

            double qualityRate = totalOutput > 0 ? (double) passCount / totalOutput * 100 : 0;

            LineStatusReportVO lineA = new LineStatusReportVO();
            lineA.setName("主输送线A");
            lineA.setStatus("running");
            lineA.setOutput(String.valueOf(totalOutput));
            lineA.setOee(Math.round(avgOee * 10.0) / 10.0);
            lineA.setQuality(Math.round(qualityRate * 10.0) / 10.0);
            lineA.setRuntime(16.5);
            lineA.setTrend(5.2);
            result.add(lineA);
        }

        return result;
    }

    @Override
    public List<BottomStatsVO> getBottomStats(String type) {
        List<BottomStatsVO> stats = new ArrayList<>();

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

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        List<DeviceAlarm> todayAlarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay));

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

        return stats;
    }
}
