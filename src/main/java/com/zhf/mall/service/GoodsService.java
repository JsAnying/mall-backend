package com.zhf.mall.service;


import com.zhf.mall.dto.command.GoodsCreateRequestDTO;
import com.zhf.mall.dto.command.GoodsUpdateRequestDTO;
import com.zhf.mall.dto.query.GoodsQueryDTO;
import com.zhf.mall.dto.response.GoodsDetailDTO;
import com.zhf.mall.dto.response.GoodsListItemDTO;
import com.zhf.mall.dto.response.PageResponseDTO;

/**
 * 商品业务接口，负责闲置发布、在售列表检索及商品详情查询。
 */
public interface GoodsService {
    /**
     * 发布新闲置商品，校验分类有效性及图片归属后写入商品与图片关联。
     *
     * @param request  商品发布请求参数
     * @param username 当前登录卖家用户名
     * @return 新商品的完整详情
     */
    GoodsDetailDTO createGoods(GoodsCreateRequestDTO request, String username);

    /**
     * 编辑已发布的闲置商品，校验卖家归属、可编辑状态、乐观锁版本及图片归属后更新商品与图片关联。
     *
     * @param id       商品主键 ID
     * @param request  商品编辑请求参数（含乐观锁版本号）
     * @param username 当前登录卖家用户名
     * @return 更新后的商品完整详情
     */
    GoodsDetailDTO updateGoods(Long id, GoodsUpdateRequestDTO request, String username);

    /**
     * 分页查询公开在售商品列表。
     *
     * @param queryDTO 筛选、排序与分页条件
     * @return 分页商品列表
     */
    PageResponseDTO<GoodsListItemDTO> getGoodsList(GoodsQueryDTO queryDTO);

    /**
     * 查询单件商品详情，{@code viewerUsername} 为 {@code null} 表示游客访问。
     *
     * @param id             商品主键 ID
     * @param viewerUsername 访问者用户名（可为 null）
     * @return 商品完整详情
     */
    GoodsDetailDTO getGoodsDetail(Long id, String viewerUsername);
}
