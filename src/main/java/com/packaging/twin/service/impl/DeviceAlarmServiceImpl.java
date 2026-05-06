package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.DeviceAlarmMapper;
import com.packaging.twin.model.entity.DeviceAlarm;
import com.packaging.twin.service.DeviceAlarmService;
import org.springframework.stereotype.Service;

@Service
public class DeviceAlarmServiceImpl extends ServiceImpl<DeviceAlarmMapper, DeviceAlarm> implements DeviceAlarmService {
}
