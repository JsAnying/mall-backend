package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.response.CartItemResponseDTO;
import com.zhf.mall.service.CartService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 购物车接口控制器，负责当前登录用户的购物车操作。
 */
@RestController
@RequestMapping("/api/users/me/cart")
public class CartController {
    @Resource private CartService cart;

    /**
     * 将指定在售商品加入当前用户购物车（幂等 PUT：已在购物车中时保持原记录并返回成功）。
     *
     * @param auth    当前登录用户认证信息
     * @param goodsId 商品 ID 字符串
     * @return 商品加购状态
     */
    @PutMapping("/items/{goodsId}")
    public Result<CartItemResponseDTO> addItem(Authentication auth, @PathVariable String goodsId) {
        return Result.success(cart.addItem(auth.getName(), goodsId));
    }
}
