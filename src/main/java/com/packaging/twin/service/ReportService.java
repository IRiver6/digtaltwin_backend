package com.packaging.twin.service;

import com.packaging.twin.model.vo.*;
import java.util.List;

public interface ReportService {

    List<KpiCardVO> getKpiData(String period);

    OutputTrendVO getOutputTrend(String range);

    QualityReportVO getQualityReport(String period);

    List<DeviceEfficiencyRankingVO> getOeeRanking(int topN);

    List<LineStatusReportVO> getLineStatusReport(String period);

    List<BottomStatsVO> getBottomStats(String type);
}
