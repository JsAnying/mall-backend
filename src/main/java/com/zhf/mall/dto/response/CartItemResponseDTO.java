package com.zhf.mall.dto.response;

/**
 * 购物车加购响应数据。
 *
 * @param goodsId 商品主键 ID 字符串
 * @param inCart  是否已处于当前用户购物车中
 */
public record CartItemResponseDTO(String goodsId, boolean inCart) {}
