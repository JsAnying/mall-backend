package com.zhf.mall.controller;

import com.zhf.mall.common.Result;
import com.zhf.mall.dto.response.CartItemResponseDTO;
import com.zhf.mall.service.CartService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me/cart")
public class CartController {
    @Resource private CartService cart;

    /**
     * 添加商品到购物车
     */
    @PutMapping("/items/{goodsId}")
    public Result<CartItemResponseDTO> addItem(Authentication auth, @PathVariable String goodsId) {
        return Result.success(cart.addItem(auth.getName(), goodsId));
    }
}
