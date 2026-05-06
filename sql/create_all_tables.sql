-- =========================================
-- 包装线数字孪生 - MySQL 数据库建表脚本
-- =========================================

-- 产线主数据表
CREATE TABLE IF NOT EXISTS production_line (
    line_id VARCHAR(32) PRIMARY KEY COMMENT '产线ID: lineA, lineB',
    line_name VARCHAR(64) NOT NULL COMMENT '产线名称:主输送线A',
    line_type VARCHAR(32) COMMENT '类型:高速线/柔性线/分拣线/码垛线',
    parent_line_id VARCHAR(32) DEFAULT NULL COMMENT '父产线 (用于层级)',
    target_output INT DEFAULT 0 COMMENT '计划产量',
    shift_id VARCHAR(32) COMMENT '当前班次',
    status VARCHAR(16) DEFAULT 'running' COMMENT 'running/warning/alarm/idle',
    sort_order INT DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 物料/批次主数据表
CREATE TABLE IF NOT EXISTS material_master (
    material_id VARCHAR(64) PRIMARY KEY,
    material_name VARCHAR(128),
    material_type VARCHAR(32) COMMENT 'raw(原料)/semi(半成品)/finished(成品)',
    unit VARCHAR(16),
    spec VARCHAR(128),
    batch_rule VARCHAR(32) COMMENT '批次规则'
);

-- 设备基本信息表 (先创建！)
CREATE TABLE IF NOT EXISTS device_info (
    device_id VARCHAR(64) PRIMARY KEY,
    device_name VARCHAR(128),
    device_type VARCHAR(32),
    station_id VARCHAR(64),
    location_x DOUBLE,
    location_y DOUBLE,
    location_z DOUBLE,
    protocol VARCHAR(16),
    model_path VARCHAR(255) COMMENT '三维模型文件路径',
    line_id VARCHAR(32),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (line_id) REFERENCES production_line(line_id)
);

-- 生产批次表
CREATE TABLE IF NOT EXISTS production_batch (
    batch_id VARCHAR(64) PRIMARY KEY,
    line_id VARCHAR(32),
    material_id VARCHAR(64),
    plan_id BIGINT,
    batch_name VARCHAR(128) COMMENT '批次名称',
    batch_status VARCHAR(16) DEFAULT 'running' COMMENT 'running/completed/scrap',
    status VARCHAR(16) DEFAULT 'running' COMMENT '运行状态',
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL,
    planned_qty INT DEFAULT 0,
    actual_qty INT DEFAULT 0,
    good_qty INT DEFAULT 0,
    bad_qty INT DEFAULT 0,
    total_output BIGINT DEFAULT 0 COMMENT '总产出',
    pass_output BIGINT DEFAULT 0 COMMENT '良品数',
    fail_output BIGINT DEFAULT 0 COMMENT '不良数',
    FOREIGN KEY (line_id) REFERENCES production_line(line_id),
    FOREIGN KEY (material_id) REFERENCES material_master(material_id)
);

-- 设备级OEE/效率表
CREATE TABLE IF NOT EXISTS device_oee_hourly (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64) NOT NULL,
    stat_date DATE NOT NULL,
    stat_hour INT NOT NULL,
    record_time TIMESTAMP COMMENT '记录时间',
    availability DECIMAL(5,2) DEFAULT 0 COMMENT '时间开动率',
    performance DECIMAL(5,2) DEFAULT 0 COMMENT '性能开动率',
    quality_rate DECIMAL(5,2) DEFAULT 0 COMMENT '合格品率',
    quality DECIMAL(5,2) DEFAULT 0 COMMENT '质量率',
    oee DECIMAL(5,2) DEFAULT 0,
    oee_value DECIMAL(5,2) DEFAULT 0 COMMENT 'OEE值',
    run_time_minutes INT DEFAULT 0,
    stop_time_minutes INT DEFAULT 0,
    processed_count INT DEFAULT 0,
    output_count BIGINT DEFAULT 0 COMMENT '产出数',
    pass_count BIGINT DEFAULT 0 COMMENT '良品数',
    fail_count BIGINT DEFAULT 0 COMMENT '不良数',
    operational_state VARCHAR(32) COMMENT '运行状态',
    UNIQUE KEY uk_device_hour (device_id, stat_date, stat_hour),
    FOREIGN KEY (device_id) REFERENCES device_info(device_id)
);

-- AGV任务明细
CREATE TABLE IF NOT EXISTS agv_mission (
    mission_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agv_id VARCHAR(64) NOT NULL,
    mission_type VARCHAR(32) COMMENT 'transport/supply/transfer/delivery/charge',
    from_station VARCHAR(64),
    to_station VARCHAR(64),
    target_node VARCHAR(64) COMMENT '目标节点',
    cargo_weight DECIMAL(8,2) DEFAULT 0,
    status VARCHAR(16) DEFAULT 'pending' COMMENT 'pending/running/completed/cancelled',
    start_time TIMESTAMP NULL,
    end_time TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (agv_id) REFERENCES device_info(device_id)
);

-- 质量检测表
CREATE TABLE IF NOT EXISTS quality_record (
    record_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    line_id VARCHAR(32) NOT NULL,
    device_id VARCHAR(64) DEFAULT NULL COMMENT '检测设备ID',
    batch_no VARCHAR(64) COMMENT '批次号',
    check_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    grade VARCHAR(16) COMMENT 'grade: excellent(优等)/good(良品)/bad(不良)/pending(待检)',
    result VARCHAR(16) COMMENT 'pass/fail/pending',
    weight DECIMAL(10,2) DEFAULT NULL,
    defect_type VARCHAR(32) DEFAULT NULL COMMENT '缺陷类型',
    operator VARCHAR(32) DEFAULT NULL,
    FOREIGN KEY (line_id) REFERENCES production_line(line_id),
    FOREIGN KEY (device_id) REFERENCES device_info(device_id)
);

-- 生产计划与进度表
CREATE TABLE IF NOT EXISTS production_plan (
    plan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    line_id VARCHAR(32) NOT NULL,
    plan_date DATE NOT NULL,
    shift_id VARCHAR(32) DEFAULT 'day',
    planned_output INT NOT NULL COMMENT '计划产量',
    actual_output INT DEFAULT 0 COMMENT '实际完成',
    good_output INT DEFAULT 0 COMMENT '良品数',
    defect_output INT DEFAULT 0 COMMENT '不良数',
    completion_rate DECIMAL(5,2) DEFAULT 0,
    remaining INT GENERATED ALWAYS AS (planned_output - actual_output) STORED,
    start_time TIMESTAMP NULL,
    end_time TIMESTAMP NULL,
    UNIQUE KEY uk_line_date_shift (line_id, plan_date, shift_id),
    FOREIGN KEY (line_id) REFERENCES production_line(line_id)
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
    sensor_battery DOUBLE COMMENT 'AGV电池电量',
    sensor_speed DOUBLE COMMENT 'AGV速度',
    position_x DOUBLE COMMENT 'AGV位置X坐标',
    position_y DOUBLE COMMENT 'AGV位置Y坐标',
    obstacle_distance DOUBLE COMMENT '障碍物距离',
    counter_output BIGINT COMMENT '产出计数',
    counter_pass BIGINT COMMENT '良品计数',
    counter_fail BIGINT COMMENT '不良计数',
    connection_status VARCHAR(16) COMMENT '连接状态: online/offline',
    oee DOUBLE COMMENT 'OEE值',
    sensor_temperature DOUBLE COMMENT '温度传感器',
    sensor_pressure DOUBLE COMMENT '压力传感器',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES device_info(device_id)
);

-- 设备参数表
CREATE TABLE IF NOT EXISTS device_parameters (
    param_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64) NOT NULL,
    param_name VARCHAR(64),
    param_value TEXT,
    parameters JSON,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES device_info(device_id),
    UNIQUE KEY uk_device_param (device_id, param_name)
);

-- 告警记录表
CREATE TABLE IF NOT EXISTS device_alarms (
    alarm_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64),
    alarm_code VARCHAR(32),
    alarm_message TEXT,
    severity VARCHAR(16),
    trigger_time TIMESTAMP,
    resolved_time TIMESTAMP NULL,
    FOREIGN KEY (device_id) REFERENCES device_info(device_id),
    INDEX idx_device_time (device_id, trigger_time)
);

-- 参数变更历史
CREATE TABLE IF NOT EXISTS parameter_change_history (
    change_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id VARCHAR(64),
    param_name VARCHAR(64),
    old_value TEXT,
    new_value TEXT,
    change_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES device_info(device_id)
);

-- =========================================
-- 创建视图 (先删除再创建，兼容所有MySQL版本)
-- =========================================

DROP VIEW IF EXISTS device_efficiency_rank;

CREATE VIEW device_efficiency_rank AS
SELECT 
    device_id,
    AVG(oee) as avg_oee,
    MAX(oee) as max_oee,
    SUM(processed_count) as total_output
FROM device_oee_hourly
WHERE stat_date = CURDATE()
GROUP BY device_id
ORDER BY avg_oee DESC;

DROP VIEW IF EXISTS quality_daily_summary;

CREATE VIEW quality_daily_summary AS
SELECT 
    line_id,
    DATE(check_time) as stat_date,
    COUNT(*) as total,
    SUM(CASE WHEN grade='excellent' THEN 1 END) as excellent_count,
    SUM(CASE WHEN grade='good' THEN 1 END) as good_count,
    SUM(CASE WHEN grade='bad' THEN 1 END) as bad_count,
    SUM(CASE WHEN grade='pending' THEN 1 END) as pending_count,
    ROUND(SUM(CASE WHEN result='pass' THEN 1 END)/COUNT(*)*100,2) as pass_rate
FROM quality_record
GROUP BY line_id, DATE(check_time);
