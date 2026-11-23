package com.zhf.mall.service;

import com.zhf.mall.dto.response.CartItemResponseDTO;

/**
 * 购物车业务接口。
 */
public interface CartService {

    /**
     * 将商品加入指定用户的购物车（幂等操作）。
     *
     * @param username 当前登录用户名
     * @param goodsId  待加购的商品 ID 字符串
     * @return 商品加购状态
     */
    CartItemResponseDTO addItem(String username, String goodsId);
}
