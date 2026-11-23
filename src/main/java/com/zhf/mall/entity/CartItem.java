package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 单件购物车记录，联合主键为 (user_id, goods_id)。 */
@Data
@TableName("cart_items")
public class CartItem {
    private Long userId;
    private Long goodsId;
    private LocalDateTime createdAt;
}
