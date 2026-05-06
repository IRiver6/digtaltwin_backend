package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.DeviceOeeHourlyMapper;
import com.packaging.twin.model.entity.DeviceOeeHourly;
import com.packaging.twin.service.DeviceOeeHourlyService;
import org.springframework.stereotype.Service;

@Service
public class DeviceOeeHourlyServiceImpl extends ServiceImpl<DeviceOeeHourlyMapper, DeviceOeeHourly> implements DeviceOeeHourlyService {
}
