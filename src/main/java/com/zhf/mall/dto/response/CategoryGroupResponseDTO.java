package com.zhf.mall.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 二级分类展示分组响应 DTO，包含分组标题及下属三级商品类型列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryGroupResponseDTO {

    /** 展示分组标题。 */
    private String title;

    /** 该分组下已启用的商品类型列表。 */
    private List<CategoryTypeResponseDTO> items;
}
