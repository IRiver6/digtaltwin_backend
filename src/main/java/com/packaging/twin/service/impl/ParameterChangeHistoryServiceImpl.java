package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.ParameterChangeHistoryMapper;
import com.packaging.twin.model.entity.ParameterChangeHistory;
import com.packaging.twin.service.ParameterChangeHistoryService;
import org.springframework.stereotype.Service;

@Service
public class ParameterChangeHistoryServiceImpl extends ServiceImpl<ParameterChangeHistoryMapper, ParameterChangeHistory> implements ParameterChangeHistoryService {
}
