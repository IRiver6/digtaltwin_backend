-- 报警规则种子数据

-- 1. 称重机重量过高报警
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('称重机-重量过高', 'weigher', 'sensors.currentWeight', 'GT', '55.0', 'alarm');

-- 2. 称重机重量过低报警
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('称重机-重量过低', 'weigher', 'sensors.currentWeight', 'LT', '45.0', 'warning');

-- 3. 传送带速度异常报警
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('传送带-速度异常', 'conveyor', 'sensors.speed', 'GT', '3.0', 'alarm');

-- 4. AGV 电量不足警告
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('AGV-电量不足', 'agv', 'sensors.battery', 'LT', '20', 'warning');

-- 5. 封箱机温度过高报警
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('封箱机-温度过高', 'sealer', 'sensors.temperature', 'GT', '80.0', 'alarm');

-- 6. 视觉检测合格率低报警
INSERT INTO alarm_rules (rule_name, device_type, field, operator, threshold_value, severity) VALUES
('视觉检测-合格率低', 'vision', 'sensors.confidence', 'LT', '0.90', 'warning');