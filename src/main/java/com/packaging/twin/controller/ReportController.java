package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.model.vo.*;
import com.packaging.twin.service.ReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 报表分析控制器
 * 提供各类报表数据的API接口，包括KPI数据、产量趋势、质量统计等
 */
@RestController
@RequestMapping("/api/v1/report")
@RequiredArgsConstructor
@Api(tags = "报表分析")
public class ReportController {

    // 注入报表服务
    private final ReportService reportService;
    // 注入设备告警数据映射器
    private final DeviceAlarmMapper deviceAlarmMapper;

    /**
     * 获取核心KPI数据
     * @param period 时间周期，默认为"today"
     * @return 返回KPI卡片列表
     */
    @GetMapping("/kpi")
    @ApiOperation(value = "核心KPI数据")
    public BaseResponse<List<KpiCardVO>> getKpiData(@RequestParam(defaultValue = "today") String period) {
        return ResultUtils.success(reportService.getKpiData(period));
    }

    /**
     * 获取产线产量趋势对比数据
     * @param range 时间范围，默认为"today"
     * @return 返回产量趋势数据视图对象
     */
    @GetMapping("/output/trend")
    @ApiOperation(value = "产线产量趋势对比")
    public BaseResponse<OutputTrendVO> getOutputTrend(@RequestParam(defaultValue = "today") String range) {
        return ResultUtils.success(reportService.getOutputTrend(range));
    }

    /**
     * 获取质量分布统计数据
     * @param period 时间周期，默认为"today"
     * @return 返回质量报告视图对象
     */
    @GetMapping("/quality")
    @ApiOperation(value = "质量分布统计")
    public BaseResponse<QualityReportVO> getQualityReport(@RequestParam(defaultValue = "today") String period) {
        return ResultUtils.success(reportService.getQualityReport(period));
    }

    /**
     * 获取OEE设备排行
     * @param topN 返回的设备数量，默认为5
     * @return 返回设备效率排行列表
     */
    @GetMapping("/oee/ranking")
    @ApiOperation(value = "OEE设备排行")
    public BaseResponse<List<DeviceEfficiencyRankingVO>> getOeeRanking(@RequestParam(defaultValue = "5") int topN) {
        return ResultUtils.success(reportService.getOeeRanking(topN));
    }

    /**
     * 获取产线实时状态监控表
     * @param period 时间周期，默认为"today"
     * @return 返回产线状态报告列表
     */
    @GetMapping("/lines/status")
    @ApiOperation(value = "产线实时状态监控表")
    public BaseResponse<List<LineStatusReportVO>> getLineStatusReport(@RequestParam(defaultValue = "today") String period) {
        return ResultUtils.success(reportService.getLineStatusReport(period));
    }

    /**
     * 获取报表页告警列表
     * @param limit 返回的告警数量限制，默认为10
     * @return 返回告警列表
     */
    @GetMapping("/alerts")
    @ApiOperation(value = "报表页告警列表")
    public BaseResponse<List<AlarmVO>> getReportAlerts(@RequestParam(defaultValue = "10") int limit) {
        // 获取今天的开始和结束时间
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);

        // 查询今天的告警数据，按触发时间倒序排列
        List<DeviceAlarm> alarms = deviceAlarmMapper.selectList(
                new QueryWrapper<DeviceAlarm>()
                        .ge("trigger_time", startOfDay)
                        .le("trigger_time", endOfDay)
                        .orderByDesc("trigger_time")
                        .last("LIMIT " + limit)
        );

        // 将告警实体转换为视图对象
        List<AlarmVO> result = new ArrayList<>();
        for (DeviceAlarm alarm : alarms) {
            AlarmVO vo = new AlarmVO();
            vo.setId(alarm.getAlarmId());
            vo.setAlarmTime(alarm.getTriggerTime() != null ? alarm.getTriggerTime().toLocalTime().toString() : "");
            vo.setDeviceName(alarm.getDeviceId());
            vo.setAlarmReason(alarm.getAlarmMessage());
            vo.setLevel(alarm.getSeverity());
            result.add(vo);
        }

        return ResultUtils.success(result);
    }

    /**
     * 获取报表页底部统计数据
     * @param type 统计类型
     * @return 返回底部统计数据列表
     */
    @GetMapping("/bottom-stats")
    @ApiOperation(value = "报表页底部统计")
    public BaseResponse<List<BottomStatsVO>> getReportBottomStats(@RequestParam String type) {
        return ResultUtils.success(reportService.getBottomStats(type));
    }
}
