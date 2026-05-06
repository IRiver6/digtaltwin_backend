-- =========================================
-- 测试专用 H2 数据库初始化脚本
-- =========================================

-- 产线主数据表
CREATE TABLE IF NOT EXISTS production_line (
    line_id VARCHAR(32) PRIMARY KEY,
    line_name VARCHAR(64) NOT NULL,
    line_type VARCHAR(32),
    parent_line_id VARCHAR(32),
    target_output INT DEFAULT 0,
    shift_id VARCHAR(32),
    status VARCHAR(16) DEFAULT 'running',
    sort_order INT DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 物料/批次主数据表
CREATE TABLE IF NOT EXISTS material_master (
    material_id VARCHAR(64) PRIMARY KEY,
    material_name VARCHAR(128),
    material_type VARCHAR(32),
    unit VARCHAR(16),
    spec VARCHAR(128),
    batch_rule VARCHAR(32)
);

-- 设备基本信息表
CREATE TABLE IF NOT EXISTS device_info (
    device_id VARCHAR(64) PRIMARY KEY,
    device_name VARCHAR(128),
    device_type VARCHAR(32),
    station_id VARCHAR(64),
    location_x DOUBLE,
    location_y DOUBLE,
    location_z DOUBLE,
    protocol VARCHAR(16),
    line_id VARCHAR(32),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 生产批次表
CREATE TABLE IF NOT EXISTS production_batch (
    batch_id VARCHAR(64) PRIMARY KEY,
    line_id VARCHAR(32),
    material_id VARCHAR(64),
    plan_id BIGINT,
    batch_status VARCHAR(16) DEFAULT 'running',
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    planned_qty INT DEFAULT 0,
    actual_qty INT DEFAULT 0,
    good_qty INT DEFAULT 0,
    bad_qty INT DEFAULT 0
);

-- 设备级OEE/效率表
CREATE TABLE IF NOT EXISTS device_oee_hourly (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64) NOT NULL,
    stat_date DATE NOT NULL,
    stat_hour INT NOT NULL,
    availability DECIMAL(5,2) DEFAULT 0,
    performance DECIMAL(5,2) DEFAULT 0,
    quality_rate DECIMAL(5,2) DEFAULT 0,
    oee DECIMAL(5,2) DEFAULT 0,
    run_time_minutes INT DEFAULT 0,
    stop_time_minutes INT DEFAULT 0,
    processed_count INT DEFAULT 0,
    UNIQUE uk_device_hour (device_id, stat_date, stat_hour)
);

-- AGV任务明细
CREATE TABLE IF NOT EXISTS agv_mission (
    mission_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agv_id VARCHAR(64) NOT NULL,
    mission_type VARCHAR(32),
    from_station VARCHAR(64),
    to_station VARCHAR(64),
    cargo_weight DECIMAL(8,2) DEFAULT 0,
    status VARCHAR(16) DEFAULT 'pending',
    start_time TIMESTAMP NULL,
    end_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 质量检测表
CREATE TABLE IF NOT EXISTS quality_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    line_id VARCHAR(32) NOT NULL,
    device_id VARCHAR(64) DEFAULT NULL,
    batch_no VARCHAR(64),
    check_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    grade VARCHAR(16),
    result VARCHAR(16),
    weight DECIMAL(10,2) DEFAULT NULL,
    defect_type VARCHAR(32) DEFAULT NULL,
    operator VARCHAR(32) DEFAULT NULL
);

-- 生产计划与进度表
CREATE TABLE IF NOT EXISTS production_plan (
    plan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    line_id VARCHAR(32) NOT NULL,
    plan_date DATE NOT NULL,
    shift_id VARCHAR(32) DEFAULT 'day',
    planned_output INT NOT NULL,
    actual_output INT DEFAULT 0,
    good_output INT DEFAULT 0,
    defect_output INT DEFAULT 0,
    completion_rate DECIMAL(5,2) DEFAULT 0,
    start_time TIMESTAMP NULL,
    end_time TIMESTAMP NULL
);

-- 设备当前状态表
CREATE TABLE IF NOT EXISTS device_current_status (
    device_id VARCHAR(64) PRIMARY KEY,
    operational_state VARCHAR(32),
    control_mode VARCHAR(16),
    health_score INT,
    uptime_seconds BIGINT,
    total_processed BIGINT,
    batch_count INT,
    good_count INT,
    bad_count INT,
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 告警记录表
CREATE TABLE IF NOT EXISTS device_alarms (
    alarm_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64),
    alarm_code VARCHAR(32),
    alarm_message TEXT,
    severity VARCHAR(16),
    trigger_time TIMESTAMP,
    resolved_time TIMESTAMP NULL
);

-- 参数变更历史
CREATE TABLE IF NOT EXISTS parameter_change_history (
    change_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64),
    param_name VARCHAR(64),
    old_value TEXT,
    new_value TEXT,
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 插入测试种子数据
-- =========================================

INSERT INTO production_line (line_id, line_name, line_type, status, target_output)
VALUES ('lineA', '主包装线 A', '高速线', 'running', 1000);

INSERT INTO material_master (material_id, material_name, material_type, unit, spec)
VALUES ('MAT_RAW_001', 'PET 原料颗粒', 'raw', 'kg', '50kg/袋');

INSERT INTO device_info (device_id, device_name, device_type, station_id, location_x, location_y, location_z, protocol, line_id)
VALUES ('WEIGH_01', '称重设备 01', 'weigher', 'station_02', 100, 0, 0, 'modbus', 'lineA'),
       ('VISION_01', '视觉检测 01', 'vision', 'station_05', 400, 0, 0, 'mqtt', 'lineA'),
       ('AGV_01', 'AGV 01', 'agv', 'station_08', 700, 0, 0, 'mqtt', 'lineA');

INSERT INTO device_current_status (device_id, operational_state, control_mode, health_score, uptime_seconds, total_processed, batch_count, good_count, bad_count)
VALUES ('WEIGH_01', 'idle', 'auto', 95, 0, 0, 0, 0, 0),
       ('VISION_01', 'idle', 'auto', 97, 0, 0, 0, 0, 0),
       ('AGV_01', 'idle', 'auto', 99, 0, 0, 0, 0, 0);
