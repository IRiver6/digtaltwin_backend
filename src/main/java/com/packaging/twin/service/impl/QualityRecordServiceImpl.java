package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.QualityRecordMapper;
import com.packaging.twin.model.entity.QualityRecord;
import com.packaging.twin.service.QualityRecordService;
import org.springframework.stereotype.Service;

@Service
public class QualityRecordServiceImpl extends ServiceImpl<QualityRecordMapper, QualityRecord> implements QualityRecordService {
}
