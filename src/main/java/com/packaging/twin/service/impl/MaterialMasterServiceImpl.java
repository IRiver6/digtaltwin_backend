package com.packaging.twin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.packaging.twin.mapper.MaterialMasterMapper;
import com.packaging.twin.model.entity.MaterialMaster;
import com.packaging.twin.service.MaterialMasterService;
import org.springframework.stereotype.Service;

@Service
public class MaterialMasterServiceImpl extends ServiceImpl<MaterialMasterMapper, MaterialMaster> implements MaterialMasterService {
}
