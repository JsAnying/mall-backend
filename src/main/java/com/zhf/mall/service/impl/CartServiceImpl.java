package com.zhf.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhf.mall.common.ResultCode;
import com.zhf.mall.dto.response.CartItemResponseDTO;
import com.zhf.mall.entity.CartItem;
import com.zhf.mall.entity.Goods;
import com.zhf.mall.entity.User;
import com.zhf.mall.exception.BusinessException;
import com.zhf.mall.mapper.CartItemMapper;
import com.zhf.mall.mapper.GoodsMapper;
import com.zhf.mall.mapper.UserMapper;
import com.zhf.mall.service.CartService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 购物车业务实现类。
 * 在事务内通过行锁校验商品状态与卖家身份，保证加购操作的并发安全与幂等性。
 */
@Service
public class CartServiceImpl implements CartService {
    @Resource private UserMapper users;
    @Resource private GoodsMapper goods;
    @Resource private CartItemMapper cartItems;

    /**
     * 将指定商品加入当前用户购物车：
     * 1. 校验商品 ID 为正整数且当前用户有效；
     * 2. 使用 {@code FOR UPDATE} 锁定商品行，防止校验期间商品被下架、删除或售出；
     * 3. 拦截卖家自购与非 {@code ON_SALE} 状态商品；
     * 4. 通过 {@code ON DUPLICATE KEY UPDATE} 实现幂等写入，保留首次加购时间。
     */
    @Override
    @Transactional
    public CartItemResponseDTO addItem(String username, String goodsId) {
        long id;
        try {
            if (goodsId == null || !goodsId.matches("[0-9]+")) throw new NumberFormatException();
            id = Long.parseLong(goodsId);
            if (id <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "商品 ID 须为有效正整数");
        }
        if (username == null) throw new BusinessException(ResultCode.UNAUTHORIZED);
        User current = users.selectOne(new LambdaQueryWrapper<User>()
                .select(User::getId).eq(User::getUsername, username));
        if (current == null) throw new BusinessException(ResultCode.UNAUTHORIZED);

        Goods item = goods.selectForCartUpdate(id);
        if (item == null || item.getDeletedAt() != null) {
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }
        if (current.getId().equals(item.getSellerId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能将自己发布的商品加入购物车");
        }
        if (!"ON_SALE".equals(item.getStatus())) {
            throw new BusinessException(ResultCode.GOODS_UNAVAILABLE, "商品当前不可售，无法加入购物车");
        }
        CartItem cartItem = new CartItem();
        cartItem.setUserId(current.getId());
        cartItem.setGoodsId(id);
        cartItem.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));
        cartItems.addIfAbsent(cartItem);
        return new CartItemResponseDTO(Long.toString(id), true);
    }
}
