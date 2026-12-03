package com.zhf.mall.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.zhf.mall.dto.query.MyGoodsQueryDTO;
import com.zhf.mall.dto.response.GoodsListItemDTO;
import com.zhf.mall.dto.response.PageResponseDTO;
import com.zhf.mall.dto.response.UserOverviewResponseDTO;
import com.zhf.mall.dto.response.GoodsDetailDTO.SellerDetailDTO;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

/** 当前用户资料、概览和头像服务。 */
public interface ProfileService {




    record Profile(String id, String username, String nickname, String avatarUrl) {}
    record Upload(String avatarFileId, String avatarUrl) {}
    record Avatar(String contentType, byte[] bytes) {}

    /** 获取当前用户的公开地区和关注统计。 */
    UserOverviewResponseDTO overview(String username);

    /** 获取当前用户资料。 */
    Profile get(String username);

    /** 更新昵称或头像关联。 */
    Profile update(String username, JsonNode body);

    /** 校验并保存头像文件。 */
    Upload upload(String username, MultipartFile file) throws IOException;

    /** 按文件 ID 读取头像。 */
    Avatar avatar(String id);

    /** 获取卖家资料。 */
    SellerDetailDTO getSeller(String id);

    /** 获取当前用户发布的商品列表。 */
    PageResponseDTO<GoodsListItemDTO> getMyGoods(String name, MyGoodsQueryDTO query);
}
