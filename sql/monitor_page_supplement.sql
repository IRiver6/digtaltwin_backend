-- ============================================================
-- 监控页（productionMonitor）数据补充脚本
-- 适用：已部署库仅执行过旧版 seed、counter_* 为空、缺少多 AGV / OEE 曲线时执行。
-- 使用前请将数据库名改为实际库（或在客户端中选库后执行）。
-- ============================================================

-- 1) 产线计数仅保留在 PALLETIZER_01；其余设备 counter_* 清零，避免产线产量被重复加总
UPDATE device_current_status SET counter_output = 0, counter_pass = 0, counter_fail = 0, oee = NULL
WHERE device_id IN ('FEED_01','WEIGH_01','CONV_01','ROBOT_01','VISION_01','ROBOT_02','SEAL_01','AGV_01','AGV_02','AGV_03','AGV_04','AGV_05','AGV_06');

UPDATE device_current_status SET
    operational_state = 'running',
    counter_output = 120,
    counter_pass = 118,
    counter_fail = 2,
    oee = 98.3,
    sensor_speed = NULL
WHERE device_id = 'PALLETIZER_01';

UPDATE device_current_status SET sensor_speed = COALESCE(sensor_speed, 42.5)
WHERE device_id = 'CONV_01';

UPDATE device_current_status SET
    operational_state = 'running',
    sensor_battery = COALESCE(sensor_battery, 88),
    sensor_speed = COALESCE(sensor_speed, 1.2)
WHERE device_id = 'AGV_01';

-- 2) 额外 AGV（监控左侧「6 台」；若已存在则跳过）
INSERT IGNORE INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id)
VALUES
('AGV_02', 'AGV 02', 'agv', 'station_08b', 720, 10, 0, 'mqtt', 'lineA'),
('AGV_03', 'AGV 03', 'agv', 'station_08c', 740, 20, 0, 'mqtt', 'lineA'),
('AGV_04', 'AGV 04', 'agv', 'station_08d', 760, 30, 0, 'mqtt', 'lineA'),
('AGV_05', 'AGV 05', 'agv', 'station_08e', 780, 40, 0, 'mqtt', 'lineA'),
('AGV_06', 'AGV 06', 'agv', 'station_08f', 800, 50, 0, 'mqtt', 'lineA');

INSERT IGNORE INTO device_current_status (
    device_id, operational_state, control_mode, health_score,
    sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee
) VALUES
('AGV_02', 'running', 'auto', 98, 92, 1.1, 0, 0, 0, 0),
('AGV_03', 'idle', 'auto', 97, 76, 0, 0, 0, 0, 0),
('AGV_04', 'running', 'auto', 96, 95, 1.3, 0, 0, 0, 0),
('AGV_05', 'running', 'auto', 95, 81, 1.0, 0, 0, 0, 0),
('AGV_06', 'warning', 'auto', 94, 22, 0.5, 0, 0, 0, 0);

-- 3) 今日 CONV_01 的 OEE 小时点（供 /api/v1/oee/trend）
DELETE FROM device_oee_hourly WHERE device_id = 'CONV_01' AND stat_date = CURDATE();
INSERT INTO device_oee_hourly (device_id, stat_date, stat_hour, record_time, oee_value) VALUES
('CONV_01', CURDATE(), 9,  TIMESTAMP(CURDATE(), MAKETIME(9, 0, 0)), 81.0),
('CONV_01', CURDATE(), 10, TIMESTAMP(CURDATE(), MAKETIME(10, 0, 0)), 83.2),
('CONV_01', CURDATE(), 11, TIMESTAMP(CURDATE(), MAKETIME(11, 0, 0)), 84.5),
('CONV_01', CURDATE(), 12, TIMESTAMP(CURDATE(), MAKETIME(12, 0, 0)), 86.1),
('CONV_01', CURDATE(), 13, TIMESTAMP(CURDATE(), MAKETIME(13, 0, 0)), 85.0),
('CONV_01', CURDATE(), 14, TIMESTAMP(CURDATE(), MAKETIME(14, 0, 0)), 87.3),
('CONV_01', CURDATE(), 15, TIMESTAMP(CURDATE(), MAKETIME(15, 0, 0)), 88.0),
('CONV_01', CURDATE(), 16, TIMESTAMP(CURDATE(), MAKETIME(16, 0, 0)), 86.7);

-- 4) 一条未关闭告警（监控页右侧列表）
INSERT INTO device_alarms (device_id, alarm_code, alarm_message, severity, trigger_time, resolved_time)
SELECT 'AGV_06', 'W_AGV_LOW_BAT', 'AGV 电量偏低，请安排充电', 'warning', NOW(), NULL
WHERE NOT EXISTS (
    SELECT 1 FROM device_alarms da WHERE da.device_id = 'AGV_06' AND da.resolved_time IS NULL
);
