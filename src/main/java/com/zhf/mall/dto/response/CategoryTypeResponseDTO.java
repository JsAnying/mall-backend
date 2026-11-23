package com.zhf.mall.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 三级商品类型响应 DTO。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTypeResponseDTO {

    /** 商品类型标识（在同一一级分类内唯一）。 */
    private String id;

    /** 商品类型展示名称。 */
    private String name;
}
