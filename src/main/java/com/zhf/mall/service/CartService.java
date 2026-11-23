package com.zhf.mall.service;

import com.zhf.mall.dto.response.CartItemResponseDTO;

public interface CartService {
    CartItemResponseDTO addItem(String username, String goodsId);
}
