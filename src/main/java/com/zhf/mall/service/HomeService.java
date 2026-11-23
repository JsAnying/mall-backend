package com.zhf.mall.service;

import com.zhf.mall.dto.response.HomeRecommendationsDTO;

/**
 * 首页推荐业务接口。
 */
public interface HomeService {

    /**
     * 获取首页展示所需的启用热搜词与主视觉 Banner。
     *
     * @return 首页推荐数据
     */
    HomeRecommendationsDTO getRecommendations();
}
