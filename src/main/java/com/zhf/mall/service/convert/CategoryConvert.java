package com.zhf.mall.service.convert;


import com.zhf.mall.dto.response.CategoryGroupResponseDTO;
import com.zhf.mall.dto.response.CategoryResponseDTO;
import com.zhf.mall.dto.response.CategoryTypeResponseDTO;
import com.zhf.mall.entity.Categories;
import com.zhf.mall.entity.CategoryGroups;
import com.zhf.mall.entity.CategoryTypes;

import java.util.List;

/**
 * 商品分类实体到三级分类响应 DTO 的转换工具类。
 */
public class CategoryConvert {

    /**
     * 将三级商品类型实体转换为响应 DTO。
     *
     * @param type 商品类型实体
     * @return 三级类型响应 DTO
     */
    public static CategoryTypeResponseDTO toCategoryTypeResponseDTO(CategoryTypes type) {
        return CategoryTypeResponseDTO.builder()
                .id(type.getId())
                .name(type.getName())
                .build();
    }

    /**
     * 将二级展示分组实体及其下属商品类型列表组装为响应 DTO。
     *
     * @param group 展示分组实体
     * @param items 该分组下已启用的商品类型列表
     * @return 二级展示分组响应 DTO
     */
    public static CategoryGroupResponseDTO toCategoryGroupResponseDTO(
            CategoryGroups group,
            List<CategoryTypeResponseDTO> items
    ) {
        return CategoryGroupResponseDTO.builder()
                .title(group.getTitle())
                .items(items)
                .build();
    }

    /**
     * 将一级分类实体及其下属展示分组列表组装为响应 DTO。
     *
     * @param category 一级分类实体
     * @param groups   该分类下的展示分组列表
     * @return 一级分类响应 DTO
     */
    public static CategoryResponseDTO toCategoryResponseDTO(
            Categories category,
            List<CategoryGroupResponseDTO> groups
    ) {
        return CategoryResponseDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .icon(category.getIcon())
                .hint(category.getHint())
                .groups(groups)
                .build();
    }

}
