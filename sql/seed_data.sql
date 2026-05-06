SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM production_plan WHERE line_id = 'lineA' AND plan_date = CURDATE() AND shift_id = 'day';
DELETE FROM production_batch WHERE batch_id = 'BATCH_20240501_01';
DELETE FROM device_parameters WHERE device_id IN ('FEED_01', 'FEED_02', 'WEIGH_01', 'WEIGH_02', 'CONV_01', 'CONV_02', 'VISION_01', 'VISION_02', 'ROBOT_01', 'ROBOT_02', 'ROBOT_03', 'ROBOT_04', 'ROBOT_05', 'ROBOT_06', 'ROBOT_07', 'ROBOT_08', 'SEAL_01', 'SEAL_02', 'SEAL_03', 'SEAL_04', 'PALLETIZER_01', 'PALLETIZER_02', 'WRAP_01', 'AGV_01', 'AGV_02', 'AGV_03', 'AGV_04', 'AGV_05', 'AGV_06', 'CTRL_01', 'CTRL_02');
DELETE FROM device_current_status WHERE device_id IN ('FEED_01', 'FEED_02', 'WEIGH_01', 'WEIGH_02', 'CONV_01', 'CONV_02', 'VISION_01', 'VISION_02', 'ROBOT_01', 'ROBOT_02', 'ROBOT_03', 'ROBOT_04', 'ROBOT_05', 'ROBOT_06', 'ROBOT_07', 'ROBOT_08', 'SEAL_01', 'SEAL_02', 'SEAL_03', 'SEAL_04', 'PALLETIZER_01', 'PALLETIZER_02', 'WRAP_01', 'AGV_01', 'AGV_02', 'AGV_03', 'AGV_04', 'AGV_05', 'AGV_06', 'CTRL_01', 'CTRL_02');
DELETE FROM device_info WHERE device_id IN ('FEED_01', 'FEED_02', 'WEIGH_01', 'WEIGH_02', 'CONV_01', 'CONV_02', 'VISION_01', 'VISION_02', 'ROBOT_01', 'ROBOT_02', 'ROBOT_03', 'ROBOT_04', 'ROBOT_05', 'ROBOT_06', 'ROBOT_07', 'ROBOT_08', 'SEAL_01', 'SEAL_02', 'SEAL_03', 'SEAL_04', 'PALLETIZER_01', 'PALLETIZER_02', 'WRAP_01', 'AGV_01', 'AGV_02', 'AGV_03', 'AGV_04', 'AGV_05', 'AGV_06', 'CTRL_01', 'CTRL_02');
DELETE FROM production_line WHERE line_id IN ('lineA', 'lineB');
DELETE FROM material_master WHERE material_id IN ('MAT_RAW_001', 'MAT_SEMI_001', 'MAT_FIN_001');

SET FOREIGN_KEY_CHECKS = 1;

SET FOREIGN_KEY_CHECKS = 0;

INSERT INTO production_line (line_id, line_name, line_type, status, target_output) VALUES ('lineA', '主包装线 A', '高速线', 'running', 1000);
INSERT INTO production_line (line_id, line_name, line_type, status, target_output) VALUES ('lineB', '辅助包装线 B', '柔性线', 'idle', 500);

INSERT INTO material_master (material_id, material_name, material_type, unit, spec) VALUES ('MAT_RAW_001', 'PET 原料颗粒', 'raw', 'kg', '50kg/袋');
INSERT INTO material_master (material_id, material_name, material_type, unit, spec) VALUES ('MAT_SEMI_001', '空瓶半成品', 'semi', '个', '500ml');
INSERT INTO material_master (material_id, material_name, material_type, unit, spec) VALUES ('MAT_FIN_001', '成品瓶装水', 'finished', '箱', '24瓶/箱');

-- ===== 原料区 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, model_path, line_id) VALUES ('FEED_01', '原料机-A', 'feeder', 'station_01', -70, -20, 0, 'modbus', '/models/feeder.glb', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, model_path, line_id) VALUES ('FEED_02', '原料机-B', 'feeder', 'station_01b', -70, 20, 0, 'modbus', '/models/feeder.glb', 'lineA');

-- ===== 称重模块 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('WEIGH_01', '称重模块-01', 'weigher', 'station_02', -670, -180, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('WEIGH_02', '称重模块-02', 'weigher', 'station_02b', -670, 180, 0, 'modbus', 'lineA');

-- ===== 控制柜 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('CTRL_01', '控制柜-01', 'controller', 'station_03', -750, -500, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('CTRL_02', '控制柜-02', 'controller', 'station_03b', -750, 500, 0, 'modbus', 'lineA');

-- ===== 机械臂 (与mock文件完全一致) =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_01', '机械臂-01', 'robot', 'station_04', -600, -190, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_02', '机械臂-02', 'robot', 'station_05', -500, -210, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_03', '机械臂-03', 'robot', 'station_06', -100, -210, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_04', '机械臂-04', 'robot', 'station_07', 0, -190, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_05', '机械臂-05', 'robot', 'station_08', -600, 190, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_06', '机械臂-06', 'robot', 'station_09', -500, 210, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_07', '机械臂-07', 'robot', 'station_10', -100, 190, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('ROBOT_08', '机械臂-08', 'robot', 'station_11', 0, 210, 0, 'opcua', 'lineA');

-- ===== 输送线 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('CONV_01', '主输送线A', 'conveyor', 'station_12', -300, -200, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('CONV_02', '主输送线B', 'conveyor', 'station_12b', -300, 200, 0, 'modbus', 'lineA');

-- ===== 视觉检测 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('VISION_01', '视觉检测-01', 'vision', 'station_13', -300, -220, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('VISION_02', '视觉检测-02', 'vision', 'station_13b', -300, 220, 0, 'mqtt', 'lineA');

-- ===== 封箱机 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('SEAL_01', '封箱机-01', 'sealer', 'station_14', 180, -180, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('SEAL_02', '封箱机-02', 'sealer', 'station_15', 300, -220, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('SEAL_03', '封箱机-03', 'sealer', 'station_16', 180, 180, 0, 'modbus', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('SEAL_04', '封箱机-04', 'sealer', 'station_17', 300, 220, 0, 'modbus', 'lineA');

-- ===== AGV (与mock文件完全一致) =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_01', 'AGV-01', 'agv', 'station_18', 380, -250, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_02', 'AGV-02', 'agv', 'station_19', 440, 160, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_03', 'AGV-03', 'agv', 'station_20', 500, -210, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_04', 'AGV-04', 'agv', 'station_21', 560, 210, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_05', 'AGV-05', 'agv', 'station_22', 620, -280, 0, 'mqtt', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('AGV_06', 'AGV-06', 'agv', 'station_23', 660, 300, 0, 'mqtt', 'lineA');

-- ===== 码垛机 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('PALLETIZER_01', '码垛机-01', 'palletizer', 'station_24', 700, -250, 0, 'opcua', 'lineA');
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('PALLETIZER_02', '码垛机-02', 'palletizer', 'station_25', 700, 250, 0, 'opcua', 'lineA');

-- ===== 缠绕机 =====
INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id) VALUES ('WRAP_01', '缠绕机-01', 'wrapper', 'station_26', 850, 0, 0, 'modbus', 'lineA');

-- 设备初始状态
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('FEED_01', 'running', 'auto', 98, 3600, 0, 0, 0, 0, NULL, 120.0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('FEED_02', 'running', 'auto', 97, 3500, 0, 0, 0, 0, NULL, 100.0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('WEIGH_01', 'running', 'auto', 95, 3600, 0, 0, 0, 0, NULL, 2.2, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('WEIGH_02', 'running', 'auto', 96, 3400, 0, 0, 0, 0, NULL, 2.1, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('CTRL_01', 'running', 'auto', 99, 7200, 0, 0, 0, 0, NULL, NULL, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('CTRL_02', 'running', 'auto', 99, 7200, 0, 0, 0, 0, NULL, NULL, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('CONV_01', 'running', 'auto', 96, 3600, 0, 0, 0, 0, NULL, 42, 0, 0, 0, 94.5, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('CONV_02', 'running', 'auto', 95, 3500, 0, 0, 0, 0, NULL, 35, 0, 0, 0, 93.8, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('VISION_01', 'running', 'auto', 97, 3600, 0, 0, 0, 0, NULL, 60, 0, 0, 0, 96.2, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('VISION_02', 'running', 'auto', 98, 3400, 0, 0, 0, 0, NULL, 60, 0, 0, 0, 97.5, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_01', 'running', 'auto', 98, 3600, 0, 0, 0, 0, NULL, 80, 0, 0, 0, 95.8, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_02', 'running', 'auto', 95, 3500, 0, 0, 0, 0, NULL, 75, 0, 0, 0, 94.2, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_03', 'running', 'auto', 97, 3400, 0, 0, 0, 0, NULL, 70, 0, 0, 0, 96.1, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_04', 'idle', 'auto', 100, 3600, 0, 0, 0, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_05', 'running', 'auto', 96, 3500, 0, 0, 0, 0, NULL, 80, 0, 0, 0, 95.3, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_06', 'running', 'auto', 94, 3400, 0, 0, 0, 0, NULL, 75, 0, 0, 0, 93.9, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_07', 'running', 'auto', 99, 3600, 0, 0, 0, 0, NULL, 70, 0, 0, 0, 98.2, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('ROBOT_08', 'maintenance', 'auto', 85, 0, 0, 0, 0, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('SEAL_01', 'running', 'auto', 92, 3600, 0, 0, 0, 0, NULL, 25, 0, 0, 0, 91.5, 62.5, 0.85);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('SEAL_02', 'running', 'auto', 93, 3500, 0, 0, 0, 0, NULL, 24, 0, 0, 0, 92.1, 61.0, 0.82);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('SEAL_03', 'running', 'auto', 92, 3400, 0, 0, 0, 0, NULL, 25, 0, 0, 0, 90.8, 63.0, 0.88);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('SEAL_04', 'running', 'auto', 91, 3300, 0, 0, 0, 0, NULL, 24, 0, 0, 0, 89.7, 60.5, 0.80);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_01', 'running', 'auto', 99, 3600, 0, 0, 0, 0, 88.0, 1.2, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_02', 'running', 'auto', 98, 3500, 0, 0, 0, 0, 92.0, 1.1, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_03', 'running', 'auto', 97, 3400, 0, 0, 0, 0, 90.0, 1.0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_04', 'running', 'auto', 96, 3300, 0, 0, 0, 0, 95.0, 1.3, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_05', 'charging', 'auto', 95, 3200, 0, 0, 0, 0, 22.0, 0.0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('AGV_06', 'idle', 'auto', 94, 3100, 0, 0, 0, 0, 95.0, 0.0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('PALLETIZER_01', 'running', 'auto', 90, 3600, 120, 12, 118, 2, NULL, 15, 120, 118, 2, 98.3, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('PALLETIZER_02', 'maintenance', 'auto', 88, 0, 0, 0, 0, 0, NULL, 0, 0, 0, 0, NULL, NULL, NULL);
INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count, sensor_battery, sensor_speed, counter_output, counter_pass, counter_fail, oee, sensor_temperature, sensor_pressure) VALUES ('WRAP_01', 'running', 'auto', 94, 3600, 0, 0, 0, 0, NULL, 25, 0, 0, 0, NULL, NULL, NULL);

INSERT INTO device_parameters (device_id, parameters) VALUES ('FEED_01', '{"feedRate": 120, "hopperCapacity": 10000, "materialType": "PET"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('FEED_02', '{"feedRate": 100, "hopperCapacity": 8000, "materialType": "PET"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('WEIGH_01', '{"targetWeight": 500.0, "tolerance": 5.0}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('WEIGH_02', '{"targetWeight": 500.0, "tolerance": 5.0}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('CTRL_01', '{"controlMode": "auto", "safetyLevel": 3}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('CTRL_02', '{"controlMode": "auto", "safetyLevel": 3}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('CONV_01', '{"speed": 0.5, "direction": "forward", "beltTension": 25.0}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('CONV_02', '{"speed": 0.4, "direction": "forward", "beltTension": 22.0}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('VISION_01', '{"inspectionType": "label_quality", "thresholdPass": 0.95, "exposureTime": 50, "illuminationLevel": 80}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('VISION_02', '{"inspectionType": "label_quality", "thresholdPass": 0.95, "exposureTime": 50, "illuminationLevel": 80}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_01', '{"pickPosition": {"x": 100, "y": 200, "z": 50}, "placePosition": {"x": 300, "y": 200, "z": 50}, "speed": 80, "task": "feed"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_02', '{"pickPosition": {"x": 200, "y": 200, "z": 50}, "placePosition": {"x": 400, "y": 200, "z": 50}, "speed": 75, "task": "label"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_03', '{"pickPosition": {"x": 350, "y": 200, "z": 50}, "placePosition": {"x": 500, "y": 200, "z": 50}, "speed": 70, "task": "sort"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_04', '{"pickPosition": {"x": 450, "y": 200, "z": 50}, "placePosition": {"x": 600, "y": 200, "z": 50}, "speed": 85, "task": "pack"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_05', '{"pickPosition": {"x": 100, "y": 200, "z": 50}, "placePosition": {"x": 300, "y": 200, "z": 50}, "speed": 80, "task": "feed"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_06', '{"pickPosition": {"x": 200, "y": 200, "z": 50}, "placePosition": {"x": 400, "y": 200, "z": 50}, "speed": 75, "task": "label"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_07', '{"pickPosition": {"x": 350, "y": 200, "z": 50}, "placePosition": {"x": 500, "y": 200, "z": 50}, "speed": 70, "task": "sort"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('ROBOT_08', '{"pickPosition": {"x": 450, "y": 200, "z": 50}, "placePosition": {"x": 600, "y": 200, "z": 50}, "speed": 85, "task": "pack"}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('SEAL_01', '{"temperature": 180.0, "sealingSpeed": 25.0, "tapeTension": 3.5, "knifeInterval": 500}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('SEAL_02', '{"temperature": 178.0, "sealingSpeed": 24.0, "tapeTension": 3.5, "knifeInterval": 500}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('SEAL_03', '{"temperature": 180.0, "sealingSpeed": 25.0, "tapeTension": 3.5, "knifeInterval": 500}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('SEAL_04', '{"temperature": 178.0, "sealingSpeed": 24.0, "tapeTension": 3.5, "knifeInterval": 500}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('PALLETIZER_01', '{"patternType": "interlocking", "layerCount": 5, "itemsPerLayer": 8, "layerHeight": 250}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('PALLETIZER_02', '{"patternType": "interlocking", "layerCount": 5, "itemsPerLayer": 8, "layerHeight": 250}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('WRAP_01', '{"wrapSpeed": 15.0, "filmWidth": 500, "tension": 2.5, "layers": 4}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_01', '{"targetNode": "station_01", "speed": 0.5}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_02', '{"targetNode": "station_02", "speed": 0.5}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_03', '{"targetNode": "station_03", "speed": 0.5}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_04', '{"targetNode": "station_04", "speed": 0.5}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_05', '{"targetNode": "charging", "speed": 0.3}');
INSERT INTO device_parameters (device_id, parameters) VALUES ('AGV_06', '{"targetNode": "station_05", "speed": 0.5}');

INSERT INTO production_batch (batch_id, line_id, material_id, batch_status, planned_qty, actual_qty, good_qty, bad_qty) VALUES ('BATCH_20240501_01', 'lineA', 'MAT_RAW_001', 'running', 1000, 0, 0, 0);
INSERT INTO production_plan (line_id, plan_date, shift_id, planned_output) VALUES ('lineA', CURDATE(), 'day', 1000);

-- ===== 3D 场景坐标补充（X/Z 由前端场景映射，Y 由模型内部处理） =====
UPDATE device_info SET location_x = -70, location_y = 0, location_z = -20, station_id = 'station_01' WHERE device_id = 'FEED_01';
UPDATE device_info SET location_x = -70, location_y = 0, location_z = 20, station_id = 'station_01b' WHERE device_id = 'FEED_02';
UPDATE device_info SET location_x = -67, location_y = 0, location_z = -18, station_id = 'station_02' WHERE device_id = 'WEIGH_01';
UPDATE device_info SET location_x = -67, location_y = 0, location_z = 18, station_id = 'station_02b' WHERE device_id = 'WEIGH_02';
UPDATE device_info SET location_x = -75, location_y = 0, location_z = -50, station_id = 'station_03' WHERE device_id = 'CTRL_01';
UPDATE device_info SET location_x = -75, location_y = 0, location_z = 50, station_id = 'station_03b' WHERE device_id = 'CTRL_02';
UPDATE device_info SET location_x = -60, location_y = 0, location_z = -19, station_id = 'station_04' WHERE device_id = 'ROBOT_01';
UPDATE device_info SET location_x = -50, location_y = 0, location_z = -21, station_id = 'station_05' WHERE device_id = 'ROBOT_02';
UPDATE device_info SET location_x = -10, location_y = 0, location_z = -21, station_id = 'station_06' WHERE device_id = 'ROBOT_03';
UPDATE device_info SET location_x = 0, location_y = 0, location_z = -19, station_id = 'station_07' WHERE device_id = 'ROBOT_04';
UPDATE device_info SET location_x = -60, location_y = 0, location_z = 19, station_id = 'station_08' WHERE device_id = 'ROBOT_05';
UPDATE device_info SET location_x = -50, location_y = 0, location_z = 21, station_id = 'station_09' WHERE device_id = 'ROBOT_06';
UPDATE device_info SET location_x = -10, location_y = 0, location_z = 19, station_id = 'station_10' WHERE device_id = 'ROBOT_07';
UPDATE device_info SET location_x = 0, location_y = 0, location_z = 21, station_id = 'station_11' WHERE device_id = 'ROBOT_08';
UPDATE device_info SET location_x = -30, location_y = 0, location_z = -20, station_id = 'station_12' WHERE device_id = 'CONV_01';
UPDATE device_info SET location_x = -30, location_y = 0, location_z = 20, station_id = 'station_12b' WHERE device_id = 'CONV_02';
UPDATE device_info SET location_x = -30, location_y = 0, location_z = -22, station_id = 'station_13' WHERE device_id = 'VISION_01';
UPDATE device_info SET location_x = -30, location_y = 0, location_z = 22, station_id = 'station_13b' WHERE device_id = 'VISION_02';
UPDATE device_info SET location_x = 18, location_y = 0, location_z = -18, station_id = 'station_14' WHERE device_id = 'SEAL_01';
UPDATE device_info SET location_x = 30, location_y = 0, location_z = -22, station_id = 'station_15' WHERE device_id = 'SEAL_02';
UPDATE device_info SET location_x = 18, location_y = 0, location_z = 18, station_id = 'station_16' WHERE device_id = 'SEAL_03';
UPDATE device_info SET location_x = 30, location_y = 0, location_z = 22, station_id = 'station_17' WHERE device_id = 'SEAL_04';
UPDATE device_info SET location_x = 38, location_y = 0, location_z = -25, station_id = 'station_18' WHERE device_id = 'AGV_01';
UPDATE device_info SET location_x = 44, location_y = 0, location_z = 16, station_id = 'station_19' WHERE device_id = 'AGV_02';
UPDATE device_info SET location_x = 50, location_y = 0, location_z = -21, station_id = 'station_20' WHERE device_id = 'AGV_03';
UPDATE device_info SET location_x = 56, location_y = 0, location_z = 21, station_id = 'station_21' WHERE device_id = 'AGV_04';
UPDATE device_info SET location_x = 62, location_y = 0, location_z = -28, station_id = 'station_22' WHERE device_id = 'AGV_05';
UPDATE device_info SET location_x = 66, location_y = 0, location_z = 30, station_id = 'station_23' WHERE device_id = 'AGV_06';
UPDATE device_info SET location_x = 70, location_y = 0, location_z = -25, station_id = 'station_24' WHERE device_id = 'PALLETIZER_01';
UPDATE device_info SET location_x = 70, location_y = 0, location_z = 25, station_id = 'station_25' WHERE device_id = 'PALLETIZER_02';
UPDATE device_info SET location_x = 85, location_y = 0, location_z = 0, station_id = 'station_26' WHERE device_id = 'WRAP_01';

SET FOREIGN_KEY_CHECKS = 1;
