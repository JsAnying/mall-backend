package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.command.GoodsCreateRequestDTO;
import com.zhf.mall.dto.command.GoodsUpdateRequestDTO;
import com.zhf.mall.dto.query.GoodsQueryDTO;
import com.zhf.mall.dto.response.GoodsDetailDTO;
import com.zhf.mall.dto.response.GoodsListItemDTO;
import com.zhf.mall.dto.response.PageResponseDTO;
import com.zhf.mall.service.GoodsService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 商品接口控制器，提供商品分页检索、详情查看及闲置发布接口。
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {
    @Resource
    private GoodsService goodsService;

    /**
     * 分页查询在售商品列表，支持关键词、分类、类型、价格区间与排序筛选。
     *
     * @param queryDTO 列表查询与分页参数
     * @return 商品列表分页结果
     */
    @GetMapping
    public Result<PageResponseDTO<GoodsListItemDTO>> getGoodsList(@Valid @ModelAttribute GoodsQueryDTO queryDTO) {
        return Result.success(goodsService.getGoodsList(queryDTO));
    }

    /**
     * 获取单件商品详情。支持匿名与登录访问，已登录时会附带当前用户的收藏状态，
     * 且卖家本人可查看自己已下架（OFF_SHELF）的商品。
     *
     * @param id   商品主键 ID
     * @param auth 当前认证信息（游客访问时为 null）
     * @return 商品完整详情
     */
    @GetMapping("/{id}")
    public Result<GoodsDetailDTO> getGoodsDetail(@PathVariable("id") Long id, Authentication auth) {
        String viewerUsername = auth == null ? null : auth.getName();
        return Result.success(goodsService.getGoodsDetail(id, viewerUsername));
    }

    /**
     * 发布新闲置商品，需登录且只能引用本人已上传的商品图片。
     *
     * @param request 商品发布参数
     * @param auth    当前登录卖家认证信息
     * @return 新发布商品的完整详情
     */
    @PostMapping
    public Result<GoodsDetailDTO> createGoods(@Valid @RequestBody GoodsCreateRequestDTO request, Authentication auth) {
        return Result.success(goodsService.createGoods(request, auth.getName()));
    }

    /**
     * 编辑已发布的闲置商品，需登录且仅限卖家本人操作，仅允许编辑在售（ON_SALE）或已下架（OFF_SHELF）商品。
     *
     * @param id      商品主键 ID
     * @param request 商品编辑参数（含乐观锁版本号 version）
     * @param auth    当前登录卖家认证信息
     * @return 更新后的商品完整详情（version 自增 1）
     */
    @PutMapping("/{id}")
    public Result<GoodsDetailDTO> updateGoods(
            @PathVariable("id") Long id,
            @Valid @RequestBody GoodsUpdateRequestDTO request,
            Authentication auth) {
        return Result.success(goodsService.updateGoods(id, request, auth.getName()));
    }
}
