package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.AgvMissionMapper;
import com.packaging.twin.model.entity.AgvMission;
import com.packaging.twin.service.AgvMissionService;
import org.springframework.stereotype.Service;

@Service
public class AgvMissionServiceImpl extends ServiceImpl<AgvMissionMapper, AgvMission> implements AgvMissionService {
}
