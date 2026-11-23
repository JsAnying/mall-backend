package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.response.CategoryResponseDTO;
import com.zhf.mall.service.CategoryService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品分类控制器，提供公开的三级分类树（一级分类 → 展示分组 → 商品类型）。
 */
@RequestMapping("/api")
@RestController
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    /**
     * 获取全部已启用的分类目录结构，按配置的 sortOrder 升序排列。
     *
     * @return 完整分类树列表
     */
    @GetMapping("/categories")
    public Result<List<CategoryResponseDTO>> getCategories() {
        return Result.success(categoryService.getCategories());
    }
}
