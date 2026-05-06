package com.packaging.twin.controller;

import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.service.SimulationService;
import com.packaging.twin.service.impl.SimulationServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/simulation")
@RequiredArgsConstructor
@Api(tags = "模拟器控制")
public class SimulationController {

    private final SimulationService simulationService;
    private final SimulationServiceImpl simulationServiceImpl;

    @PostMapping("/start")
    @ApiOperation(value = "启动模拟器")
    public BaseResponse<String> start() {
        simulationService.start();
        return ResultUtils.success("模拟器已启动");
    }

    @PostMapping("/stop")
    @ApiOperation(value = "停止模拟器")
    public BaseResponse<String> stop() {
        simulationService.stop();
        return ResultUtils.success("模拟器已停止");
    }

    @PostMapping("/pause")
    @ApiOperation(value = "暂停模拟器")
    public BaseResponse<String> pause() {
        simulationService.pause();
        return ResultUtils.success("模拟器已暂停");
    }

    @PostMapping("/resume")
    @ApiOperation(value = "恢复模拟器")
    public BaseResponse<String> resume() {
        simulationService.resume();
        return ResultUtils.success("模拟器已恢复");
    }

    @GetMapping("/status")
    @ApiOperation(value = "获取模拟器状态")
    public BaseResponse<Map<String, Object>> getStatus() {
        Map<String, Object> status = simulationServiceImpl.getSimulationStats();
        return ResultUtils.success(status);
    }
}