package com.packaging.twin.config;

import com.packaging.twin.mapper.ProductionPlanMapper;
import com.packaging.twin.model.entity.ProductionPlan;
import com.packaging.twin.model.vo.TodayDashboardVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.packaging.twin.service.DashboardService;
import com.packaging.twin.service.SimulationService;
import com.packaging.twin.service.WebSocketPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 按固定间隔推送与数据库/仪表盘一致的生产快照。
 * <p>
 * 产线模拟<strong>未运行</strong>时 {@link com.packaging.twin.service.impl.SimulationServiceImpl} 不会调用
 * {@link WebSocketPushService#sendProductionData}，会导致前端 WebSocket 仅有连接而无业务帧。
 * 模拟运行中则由模拟线程推送，本任务跳过以免抢占 5 秒节流。
 */
@Component // 将此类标记为Spring组件，使其成为Spring容器管理的Bean
@RequiredArgsConstructor // 使用Lombok生成包含final字段的构造函数
@Slf4j // 使用Lombok生成日志记录器
public class RealtimeProductionPushScheduler { // 实时生产推送调度器，负责定期推送生产数据到前端

    private final DashboardService dashboardService; // 仪表盘服务，用于获取仪表盘数据
    private final WebSocketPushService webSocketPushService; // WebSocket推送服务，用于向客户端推送数据
    private final SimulationService simulationService; // 模拟服务，用于检查模拟运行状态
    private final ProductionPlanMapper productionPlanMapper; // 生产计划Mapper



    /**
     * 每5秒执行一次生产快照推送任务
     * 当模拟服务正在运行且未暂停时，跳过推送
     */
    @Scheduled(fixedRate = 5000) // 使用Spring的定时任务注解，每5秒执行一次
    public void pushProductionSnapshot() { // 推送生产快照方法
        // 如果模拟服务正在运行且未暂停，则直接返回，不执行推送
        if (simulationService.isRunning() && !simulationService.isPaused()) {
            return;
        }
        try {
            // 获取今日仪表盘数据
            TodayDashboardVO today = dashboardService.getTodayDashboardVO();
            // 获取产线状态数据
            List<Map<String, Object>> statusRows = dashboardService.getProductionLinesStatus();

            // 构建生产数据Map - 包含所有前端需要的字段
            Map<String, Object> productionData = new HashMap<>();
            
            // 今日总产量
            productionData.put("totalLineOutput", today.getTodayActualOutput());
            productionData.put("todayTotalOutput", today.getTodayActualOutput());
            
            // 计划完成率
            productionData.put("totalPlanCompletion", today.getTotalPlanCompletion());
            
            // OEE效率
            productionData.put("totalOee", today.getTotalOee());
            productionData.put("oee", today.getTotalOee());
            
            // 质量合格率
            productionData.put("totalQualityRate", today.getTotalQualityRate());
            productionData.put("quality", today.getTotalQualityRate());
            
            // 良品数和不良品数
            productionData.put("goodCount", today.getGoodCount());
            productionData.put("badCount", today.getBadCount());
            
            // 今日计划产出和实际产出
            productionData.put("todayPlanOutput", today.getTodayPlanOutput());
            productionData.put("todayActualOutput", today.getTodayActualOutput());
            productionData.put("todayRemainingOutput", today.getTodayRemainingOutput());

            // 处理产线数据
            List<Map<String, Object>> lines = new ArrayList<>();
            // 遍历状态行数据
            for (Map<String, Object> row : statusRows) {
                // 创建单条产线数据Map
                Map<String, Object> line = new HashMap<>();
                // 添加产线ID
                line.put("id", row.get("id"));
                // 添加产线状态
                line.put("status", row.get("status"));
                // 处理产量数据，确保为Long类型
                Object out = row.get("output");
                if (out instanceof Number) {
                    line.put("output", ((Number) out).longValue());
                } else if (out != null) {
                    line.put("output", out);
                }
                // 处理速度数据，默认值为45
                Object speedVal = row.get("speed");
                int speed = 45;
                if (speedVal instanceof Number && ((Number) speedVal).doubleValue() > 0) {
                    speed = (int) Math.round(((Number) speedVal).doubleValue());
                }
                line.put("speed", speed);

                // 计算负载率
                int total = toInt(row.get("totalDevices"));
                int running = toInt(row.get("runningCount"));
                line.put("load", total > 0 ? (int) Math.round(100.0 * running / total) : 78);

                // 将处理后的产线数据添加到列表中
                lines.add(line);
            }
            // 将产线数据添加到生产数据中
            productionData.put("lines", lines);

            // 通过WebSocket推送生产数据
            webSocketPushService.sendProductionData(productionData);
        } catch (Exception e) {
            // 记录警告日志，说明推送失败
            log.warn("Failed to push production snapshot over WebSocket", e);
        }
    }

    /**
     * 将对象转换为int类型
     * @param o 要转换的对象
     * @return 转换后的int值，如果对象为null或无法转换则返回0
     */
    private static int toInt(Object o) {
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        return 0;
    }
}
