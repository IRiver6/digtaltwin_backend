package com.packaging.twin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.packaging.twin.model.entity.ProductionPlan;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductionPlanMapper extends BaseMapper<ProductionPlan> {
}
