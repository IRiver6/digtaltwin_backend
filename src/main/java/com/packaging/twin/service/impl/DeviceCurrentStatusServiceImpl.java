package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.DeviceCurrentStatusMapper;
import com.packaging.twin.model.entity.DeviceCurrentStatus;
import com.packaging.twin.service.DeviceCurrentStatusService;
import org.springframework.stereotype.Service;

@Service
public class DeviceCurrentStatusServiceImpl extends ServiceImpl<DeviceCurrentStatusMapper, DeviceCurrentStatus> implements DeviceCurrentStatusService {
}
