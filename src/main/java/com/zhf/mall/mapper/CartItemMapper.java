package com.zhf.mall.mapper;

import com.zhf.mall.entity.CartItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartItemMapper {
    /** 联合主键冲突时保留原记录及首次加入时间。 */
    @Insert("""
            INSERT INTO cart_items (user_id, goods_id, created_at)
            VALUES (#{userId}, #{goodsId}, #{createdAt})
            ON DUPLICATE KEY UPDATE goods_id = #{goodsId}
            """)
    int addIfAbsent(CartItem item);
}
