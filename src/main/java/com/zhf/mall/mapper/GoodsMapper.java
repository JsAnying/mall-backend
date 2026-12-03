package com.zhf.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhf.mall.dto.command.GoodsUpdateRequestDTO;
import com.zhf.mall.entity.Goods;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 闲置商品数据库操作，包含商品主表 CRUD 及图片、封面、收藏与加购行锁查询。
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    /**
     * 按传入的图片文件 ID 顺序批量写入商品图片关联，{@code sort_order} 从 1 开始递增。
     */
    @Insert("""
            <script>
            INSERT INTO goods_images (goods_id, seller_id, file_id, purpose, sort_order) VALUES
            <foreach collection="ids" item="id" index="index" separator=",">
              (#{goodsId}, #{sellerId}, #{id}, 'GOODS', #{index} + 1)
            </foreach>
            </script>
            """)
    int insertImages(@Param("goodsId") Long goodsId, @Param("sellerId") Long sellerId,
                     @Param("ids") List<String> ids);

    /** 在事务内锁住商品，避免校验与购物车写入之间状态发生变化。 */
    @Select("SELECT id, seller_id, status, deleted_at FROM goods WHERE id = #{id} FOR UPDATE")
    Goods selectForCartUpdate(@Param("id") Long id);

    /**
     * 批量读取当前页商品的首张图片地址。
     *
     * @param goodsIds 当前页的商品 ID，调用方在空页时跳过此查询
     * @return 已绑定首图的商品 ID 与对应的图片地址
     */
    @Select("""
    <script>
    SELECT gi.goods_id AS goodsId, f.url AS url
    FROM goods_images gi
    JOIN uploaded_files f ON f.id = gi.file_id
    WHERE gi.sort_order = 1
      AND gi.goods_id IN
      <foreach collection="goodsIds" item="id" open="(" separator="," close=")">
        #{id}
      </foreach>
    </script>
    """)
    List<CoverRow> selectCovers(@Param("goodsIds") List<Long> goodsIds);

    /** 封面查询结果，供服务层按商品 ID 查找图片地址。 */
    record CoverRow(Long goodsId, String url) {}

    /** 按展示位置读取详情页的全部图片。 */
    @Select("""
            SELECT gi.file_id AS fileId, f.url, gi.sort_order AS sortOrder
            FROM goods_images gi
            JOIN uploaded_files f ON f.id = gi.file_id
            WHERE gi.goods_id = #{goodsId}
            ORDER BY gi.sort_order ASC
            """)
    List<ImageRow> selectImages(@Param("goodsId") Long goodsId);

    record ImageRow(String fileId, String url, int sortOrder) {}

    /** 检查用户是否已收藏该商品。 */
    @Select("SELECT COUNT(*) FROM goods_favorites WHERE user_id = #{userId} AND goods_id = #{goodsId}")
    long countFavorite(@Param("userId") Long userId, @Param("goodsId") Long goodsId);

    /** 删除指定商品现有的全部图片顺序关联，供编辑商品时重写图片列表使用。 */
    @Delete("DELETE FROM goods_images WHERE goods_id = #{goodsId}")
    int deleteImages(@Param("goodsId") Long goodsId);

    /**
     * 基于乐观锁版本号与可编辑状态更新商品主表，成功时将 {@code version} 自增 1。
     */
    @Update("""
            UPDATE goods
            SET category_id = #{req.categoryId},
                type_id = #{req.typeId},
                title = #{req.title},
                description = #{req.description},
                price = #{req.price},
                condition_code = #{req.condition},
                location = #{req.location},
                version = version + 1,
                updated_at = #{updatedAt}
            WHERE id = #{id}
              AND seller_id = #{sellerId}
              AND version = #{req.version}
              AND status IN ('ON_SALE', 'OFF_SHELF')
              AND deleted_at IS NULL
            """)
    int updateWithVersion(@Param("id") Long id,
                          @Param("sellerId") Long sellerId,
                          @Param("req") GoodsUpdateRequestDTO req,
                          @Param("updatedAt") LocalDateTime updatedAt);
}
