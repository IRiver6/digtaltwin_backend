package com.packaging.twin.service;

import java.util.Map;

public interface SimulationService {
    void start();
    void stop();
    void pause();
    void resume();
    boolean isRunning();
    boolean isPaused();
    String getStatus();
    Map<String, Object> getSimulationStats();
}