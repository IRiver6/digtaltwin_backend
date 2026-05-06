-- =========================================
-- 完整的表和视图删除脚本
-- =========================================

-- 先删除视图
DROP VIEW IF EXISTS quality_daily_summary;
DROP VIEW IF EXISTS device_efficiency_rank;

-- 删除表（按依赖关系顺序删除）
DROP TABLE IF EXISTS parameter_change_history;
DROP TABLE IF EXISTS device_alarms;
DROP TABLE IF EXISTS device_parameters;
DROP TABLE IF EXISTS device_current_status;
DROP TABLE IF EXISTS production_plan;
DROP TABLE IF EXISTS quality_record;
DROP TABLE IF EXISTS agv_mission;
DROP TABLE IF EXISTS device_oee_hourly;
DROP TABLE IF EXISTS production_batch;
DROP TABLE IF EXISTS device_info;
DROP TABLE IF EXISTS material_master;
DROP TABLE IF EXISTS production_line;
