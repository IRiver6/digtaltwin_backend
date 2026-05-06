package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.ProductionBatchMapper;
import com.packaging.twin.model.entity.ProductionBatch;
import com.packaging.twin.service.ProductionBatchService;
import org.springframework.stereotype.Service;

@Service
public class ProductionBatchServiceImpl extends ServiceImpl<ProductionBatchMapper, ProductionBatch> implements ProductionBatchService {
}
