CREATE TABLE IF NOT EXISTS alarm_rules (
    rule_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '规则ID',
    rule_name VARCHAR(128) NOT NULL COMMENT '规则名称',
    device_id VARCHAR(64) COMMENT '设备ID，NULL表示适用于所有同类设备',
    device_type VARCHAR(32) COMMENT '设备类型',
    field VARCHAR(64) NOT NULL COMMENT '监控字段，如 sensors.currentWeight',
    operator VARCHAR(16) NOT NULL COMMENT '操作符：GT/LT/EQ/BETWEEN/ABS_DIFF_GT',
    threshold_value VARCHAR(64) COMMENT '阈值，当 operator 非 BETWEEN 时使用',
    threshold_low VARCHAR(64) COMMENT '下限，当 operator 为 BETWEEN 时使用',
    threshold_high VARCHAR(64) COMMENT '上限，当 operator 为 BETWEEN 时使用',
    severity VARCHAR(16) NOT NULL COMMENT '严重级别：info/warning/alarm',
    enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_device_id (device_id),
    INDEX idx_device_type (device_type),
    INDEX idx_enabled (enabled)
) COMMENT '报警规则表';