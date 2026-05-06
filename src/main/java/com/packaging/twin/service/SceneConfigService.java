package com.packaging.twin.service;

import com.packaging.twin.controller.SceneConfigController;

public interface SceneConfigService {
    SceneConfigController.SceneConfig getSceneConfig(boolean isSimulator);
}
