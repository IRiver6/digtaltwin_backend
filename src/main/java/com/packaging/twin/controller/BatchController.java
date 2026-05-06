package com.packaging.twin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.common.BaseResponse;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.common.ResultUtils;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.mapper.ProductionBatchMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.model.entity.ProductionBatch;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 批次管理控制器
 * 提供批次管理的RESTful API，包括开始新批次、结束批次、查询批次列表和批次详情等功能
 */
@RestController
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
@Api(tags = "批次管理")
public class BatchController {

    // 注入生产批次数据访问层
    private final ProductionBatchMapper productionBatchMapper;
    // 注入设备当前状态数据访问层
    private final DeviceCurrentStatusMapper deviceCurrentStatusMapper;

    // 批次ID前缀常量
    private static final String BATCH_PREFIX = "BATCH-";

    /**
     * 开始新批次
     * @return 返回包含批次ID、名称、开始时间和状态的响应结果
     */
    @PostMapping("/start")
    @ApiOperation(value = "开始新批次")
    public BaseResponse<Map<String, Object>> startBatch() {
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 查询所有未结束的批次
        List<ProductionBatch> activeBatches = productionBatchMapper.selectList(
                new QueryWrapper<ProductionBatch>().isNull("end_time")
        );

        // 如果存在未结束的批次，抛出异常
        if (!activeBatches.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "存在未结束的批次，请先结束当前批次");
        }

        // 生成批次ID
        long batchCount = productionBatchMapper.selectCount(null) + 1;
        String batchId = BATCH_PREFIX + String.format("%05d", batchCount);

        // 创建新批次对象
        ProductionBatch batch = new ProductionBatch();
        batch.setBatchId(batchId);
        batch.setBatchName("批次 " + batchCount);
        batch.setStartTime(now);
        batch.setStatus("running");
        batch.setTotalOutput(0L);
        batch.setPassOutput(0L);
        batch.setFailOutput(0L);

        // 插入新批次到数据库
        productionBatchMapper.insert(batch);

        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("batchId", batchId);
        result.put("batchName", batch.getBatchName());
        result.put("startTime", now.toString());
        result.put("status", "running");

        return ResultUtils.success(result);
    }

    /**
     * 结束指定批次
     * @param batchId 要结束的批次ID
     * @return 返回包含批次ID、结束时间、状态和产量统计的响应结果
     */
    @PostMapping("/{batchId}/end")
    @ApiOperation(value = "结束批次")
    public BaseResponse<Map<String, Object>> endBatch(@PathVariable String batchId) {
        // 查询指定批次
        ProductionBatch batch = productionBatchMapper.selectOne(
                new QueryWrapper<ProductionBatch>().eq("batch_id", batchId)
        );

        // 如果批次不存在，抛出异常
        if (batch == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "批次不存在");
        }

        // 如果批次已结束，抛出异常
        if (batch.getEndTime() != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "批次已结束");
        }

        // 获取当前时间并更新批次状态
        LocalDateTime now = LocalDateTime.now();
        batch.setEndTime(now);
        batch.setStatus("completed");

        // 统计设备产量数据
        long totalOutput = 0;
        long passOutput = 0;
        long failOutput = 0;

        List<DeviceCurrentStatus> allStatuses = deviceCurrentStatusMapper.selectList(null);
        for (DeviceCurrentStatus status : allStatuses) {
            totalOutput += status.getCounterOutput() != null ? status.getCounterOutput() : 0;
            passOutput += status.getCounterPass() != null ? status.getCounterPass() : 0;
            failOutput += status.getCounterFail() != null ? status.getCounterFail() : 0;
        }

        // 更新批次产量数据
        batch.setTotalOutput(totalOutput);
        batch.setPassOutput(passOutput);
        batch.setFailOutput(failOutput);

        // 更新批次信息到数据库
        productionBatchMapper.updateById(batch);

        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("batchId", batchId);
        result.put("endTime", now.toString());
        result.put("status", "completed");
        result.put("totalOutput", totalOutput);
        result.put("passOutput", passOutput);
        result.put("failOutput", failOutput);

        return ResultUtils.success(result);
    }

    /**
     * 查询批次列表
     * @param status 状态筛选条件（可选）
     * @param 页码（默认为1）
     * @param size 每页大小（默认为10）
     * @return 返回批次列表
     */
    @GetMapping
    @ApiOperation(value = "查询批次列表")
    public BaseResponse<List<ProductionBatch>> listBatches(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 构建查询条件
        QueryWrapper<ProductionBatch> queryWrapper = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("start_time");

        // 执行查询并返回结果
        List<ProductionBatch> batches = productionBatchMapper.selectList(queryWrapper);

        return ResultUtils.success(batches);
    }

    /**
     * 查询批次详情
     * @param batchId 批次ID
     * @return 返回批次详情
     */
    @GetMapping("/{batchId}")
    @ApiOperation(value = "查询批次详情")
    public BaseResponse<ProductionBatch> getBatchDetail(@PathVariable String batchId) {
        // 查询指定批次
        ProductionBatch batch = productionBatchMapper.selectOne(
                new QueryWrapper<ProductionBatch>().eq("batch_id", batchId)
        );

        // 如果批次不存在，抛出异常
        if (batch == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "批次不存在");
        }

        return ResultUtils.success(batch);
    }
}