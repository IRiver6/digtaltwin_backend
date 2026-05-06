package com.packaging.twin.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.packaging.twin.common.ErrorCode;
import com.packaging.twin.exception.BusinessException;
import com.packaging.twin.mapper.AlarmRuleMapper;
import com.packaging.twin.model.entity.AlarmRule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlarmRuleService {

    private final AlarmRuleMapper alarmRuleMapper;

    public Page<AlarmRule> listByPage(int page, int size) {
        Page<AlarmRule> pageParam = new Page<>(page, size);
        return alarmRuleMapper.selectPage(pageParam, new QueryWrapper<AlarmRule>().orderByDesc("rule_id"));
    }

    public List<AlarmRule> getAllEnabledRules() {
        return alarmRuleMapper.selectAllEnabled();
    }

    public List<AlarmRule> getRulesByDeviceId(String deviceId) {
        return alarmRuleMapper.selectApplicableRules(deviceId);
    }

    public List<AlarmRule> getRulesByDeviceType(String deviceType) {
        return alarmRuleMapper.selectByDeviceType(deviceType);
    }

    public AlarmRule getById(Long ruleId) {
        AlarmRule rule = alarmRuleMapper.selectById(ruleId);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警规则不存在");
        }
        return rule;
    }

    public boolean save(AlarmRule rule) {
        return alarmRuleMapper.insert(rule) > 0;
    }

    public boolean update(AlarmRule rule) {
        if (rule.getRuleId() == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "规则ID不能为空");
        }
        return alarmRuleMapper.updateById(rule) > 0;
    }

    public boolean delete(Long ruleId) {
        return alarmRuleMapper.deleteById(ruleId) > 0;
    }

    public boolean enable(Long ruleId, boolean enabled) {
        AlarmRule rule = alarmRuleMapper.selectById(ruleId);
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "报警规则不存在");
        }
        rule.setEnabled(enabled);
        return alarmRuleMapper.updateById(rule) > 0;
    }
}