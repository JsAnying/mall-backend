package com.zhf.mall.service;

import com.zhf.mall.dto.response.CategoryResponseDTO;

import java.util.List;

/**
 * 商品分类目录业务接口。
 */
public interface CategoryService {

    /**
     * 查询所有已启用的三级分类目录树（一级分类 → 展示分组 → 商品类型）。
     *
     * @return 分类树列表
     */
    List<CategoryResponseDTO> getCategories();
}
