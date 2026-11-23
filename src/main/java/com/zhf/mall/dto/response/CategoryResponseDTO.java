package com.zhf.mall.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 一级商品分类响应 DTO，包含下属二级展示分组列表。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponseDTO {

    /** 一级分类唯一标识（如 {@code digital}）。 */
    private String id;

    /** 一级分类名称。 */
    private String name;

    /** 前端内置图标标识名，仅允许受信任名称，不返回可执行 HTML。 */
    private String icon;

    /** 分类副标题或简短提示。 */
    private String hint;

    /** 该一级分类下的二级展示分组列表。 */
    private List<CategoryGroupResponseDTO> groups;
}
