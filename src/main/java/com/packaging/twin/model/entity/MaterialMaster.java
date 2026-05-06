package com.packaging.twin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("material_master")
public class MaterialMaster {
    @TableId
    private String materialId;
    private String materialName;
    private String materialType;
    private String unit;
    private String spec;
    private String batchRule;
}
