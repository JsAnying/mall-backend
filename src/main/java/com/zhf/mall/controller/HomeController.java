package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.response.HomeRecommendationsDTO;
import com.zhf.mall.service.HomeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页公开接口控制器，提供热搜词与主视觉 Banner 推荐数据。
 */
@RequestMapping("/api/home")
@RestController
public class HomeController {

    @Resource
    private HomeService homeService;

    /**
     * 获取首页推荐内容（按顺序返回已启用的热搜词列表与当前启用的 Banner）。
     *
     * @return 首页推荐数据
     */
    @GetMapping("/recommendations")
    public Result<HomeRecommendationsDTO> recommendations() {
        return Result.success(homeService.getRecommendations());
    }
}
