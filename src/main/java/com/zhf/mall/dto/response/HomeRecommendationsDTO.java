package com.zhf.mall.dto.response;

import java.util.List;

/**
 * 首页推荐展示数据。
 *
 * @param hotSearches 按排序配置返回的启用热搜词列表
 * @param banner      当前启用的主视觉 Banner；未配置启用项时为 null
 */
public record HomeRecommendationsDTO(
        List<String> hotSearches,
        BannerDTO banner
) {
    /** 首页主视觉 Banner 展示数据。 */
    public record BannerDTO(
            String title,
            String subtitle,
            String buttonText,
            String imageUrl,
            String targetCategoryId
    ) {}

}
