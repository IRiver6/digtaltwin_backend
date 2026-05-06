package com.packaging.twin.service;

import java.util.Map;

public interface RuleEngineService {
    void evaluateRules(String deviceId, String deviceType, Map<String, Object> data);
    void evaluateRules(String deviceId, Map<String, Object> data);
}