package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 产线管理控制器
 * 提供产线状态查询、概览和详细数据等接口
 */
@RestController
@RequestMapping("/api/v1/production-lines")
@RequiredArgsConstructor
@Api(tags = "产线管理")
public class ProductionLineController {

    /**
     * 仪表盘服务依赖
     * 用于获取产线相关数据
     */
    private final DashboardService dashboardService;

    /**
     * 获取产线运行状态
     * @return 返回产线状态列表
     */
    @GetMapping("/status")
    @ApiOperation(value = "产线运行状态")
    public BaseResponse<List<Map<String, Object>>> getProductionLinesStatus() {
        return ResultUtils.success(dashboardService.getProductionLinesStatus());
    }

    /**
     * 获取产线可视化概览数据
     * @return 返回产线概览数据
     */
    @GetMapping("/overview")
    @ApiOperation(value = "产线可视化概览")
    public BaseResponse<Map<String, Object>> getProductionLineOverview() {
        return ResultUtils.success(dashboardService.getProductionLineOverview());
    }

    /**
     * 获取产线详细数据
     * @return 返回产线详细数据
     */
    @GetMapping("/detail")
    @ApiOperation(value = "产线详细数据")
    public BaseResponse<Map<String, Object>> getProductionLineDetail() {
        return ResultUtils.success(dashboardService.getProductionLineOverview());
    }
}