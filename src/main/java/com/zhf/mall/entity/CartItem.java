package com.zhf.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/** 单件购物车记录，联合主键为 (user_id, goods_id)。 */
@Data
@TableName("cart_items")
public class CartItem {
    /** 买家用户主键，对应 user.id。 */
    private Long userId;
    /** 加购的商品主键，对应 goods.id。 */
    private Long goodsId;
    /** 首次加入购物车的时间（UTC）。 */
    private LocalDateTime createdAt;
}
