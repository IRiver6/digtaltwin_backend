package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.DeviceParametersMapper;
import com.packaging.twin.model.entity.DeviceParameters;
import com.packaging.twin.service.DeviceParametersService;
import org.springframework.stereotype.Service;

@Service
public class DeviceParametersServiceImpl extends ServiceImpl<DeviceParametersMapper, DeviceParameters> implements DeviceParametersService {
}