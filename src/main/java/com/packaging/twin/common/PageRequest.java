package com.packaging.twin.common;

import com.packaging.twin.constant.CommonConstant;
import lombok.Data;

@Data // 使用Lombok的@Data注解，自动生成getter、setter、toString等方法
public class PageRequest {

    /**
     * 当前页号
     * 默认值为1
     */
    private int current = 1;

    /**
     * 页面大小
     * 默认值为10，表示每页显示10条记录
     */
    private int pageSize = 10;

    /**
     * 排序字段
     * 用于指定查询结果的排序依据字段，可以为null
     */
    private String sortField;

    /**
     * 排序顺序（默认升序）
     * 默认值为CommonConstant.SORT_ORDER_ASC，表示升序排列
     * 可以设置为降序排列（CommonConstant.SORT_ORDER_DESC）
     */
    private String sortOrder = CommonConstant.SORT_ORDER_ASC;
}
