package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.ProductionLineMapper;
import com.packaging.twin.model.entity.ProductionLine;
import com.packaging.twin.service.ProductionLineService;
import org.springframework.stereotype.Service;

@Service
public class ProductionLineServiceImpl extends ServiceImpl<ProductionLineMapper, ProductionLine> implements ProductionLineService {
}
