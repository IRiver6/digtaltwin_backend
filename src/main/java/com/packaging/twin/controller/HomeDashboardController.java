package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.model.vo.*;
import com.packaging.twin.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Api(tags = "首页仪表盘")
public class HomeDashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard/today")
    @ApiOperation(value = "今日生产概览")
    public BaseResponse<TodayDashboardVO> getTodayDashboard() {
        return ResultUtils.success(dashboardService.getTodayDashboardVO());
    }

    @GetMapping("/dashboard/production-lines/status")
    @ApiOperation(value = "产线运行状态")
    public BaseResponse<List<ProductionLineStatusVO>> getProductionLinesStatus() {
        return ResultUtils.success(dashboardService.getProductionLinesStatusVO());
    }

    @GetMapping("/dashboard/alarms/today")
    @ApiOperation(value = "今日告警")
    public BaseResponse<List<AlarmVO>> getTodayAlarms(@RequestParam(defaultValue = "10") int limit) {
        return ResultUtils.success(dashboardService.getTodayAlarmsVO(limit));
    }

    @GetMapping("/dashboard/production-lines/overview")
    @ApiOperation(value = "产线可视化概览")
    public BaseResponse<List<ProductionLineOverviewVO>> getProductionLineOverview() {
        return ResultUtils.success(dashboardService.getProductionLineOverviewVO());
    }

    @GetMapping("/dashboard/devices/efficiency/ranking")
    @ApiOperation(value = "设备效率排行")
    public BaseResponse<List<DeviceEfficiencyRankingVO>> getDeviceEfficiencyRanking(@RequestParam(defaultValue = "5") int topN) {
        return ResultUtils.success(dashboardService.getDeviceEfficiencyRankingVO(topN));
    }

    @GetMapping("/dashboard/bottom-stats")
    @ApiOperation(value = "首页底部统计")
    public BaseResponse<List<BottomStatsVO>> getBottomStats(@RequestParam String type) {
        return ResultUtils.success(dashboardService.getBottomStatsVO(type));
    }
}