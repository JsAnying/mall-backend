package com.zhf.mall.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhf.mall.dto.query.MyGoodsQueryDTO;
import com.zhf.mall.dto.response.GoodsListItemDTO;
import com.zhf.mall.dto.response.PageResponseDTO;
import com.zhf.mall.entity.Goods;
import com.zhf.mall.mapper.GoodsMapper;
import com.zhf.mall.service.convert.GoodsConvert;
import com.zhf.mall.service.ProfileService;
import com.zhf.mall.dto.response.GoodsDetailDTO.SellerDetailDTO;
import com.zhf.mall.service.convert.UserConvert;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.zhf.mall.common.ResultCode;
import com.zhf.mall.entity.User;
import com.zhf.mall.entity.UserAvatar;
import com.zhf.mall.exception.BusinessException;
import com.zhf.mall.mapper.UserAvatarMapper;
import com.zhf.mall.mapper.UserMapper;
import com.zhf.mall.mapper.UserPublicProfileMapper;
import com.zhf.mall.mapper.UserFollowMapper;
import com.zhf.mall.entity.UserPublicProfile;
import com.zhf.mall.dto.response.UserOverviewResponseDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户资料、个人中心概览、头像上传读取及公开卖家资料业务实现类。
 */
@Service
public class ProfileServiceImpl implements ProfileService {
    @Resource private UserMapper users;
    @Resource private GoodsMapper goodsMapper;
    @Resource private UserAvatarMapper avatars;
    @Resource private UserPublicProfileMapper publicProfiles;
    @Resource private UserFollowMapper follows;

    /** 从登录用户名定位账号，查询公开资料和关注数量。 */
    @Override
    public UserOverviewResponseDTO overview(String username) {
        Long userId = user(username).getId();
        UserPublicProfile publicProfile = publicProfiles.selectById(userId);
        return new UserOverviewResponseDTO(
                publicProfile == null ? null : publicProfile.getRegionLabel(),
                follows.countFollowers(userId),
                follows.countFollowing(userId),
                null); // 信用规则尚未实现，不生成示例评级。
    }

    /** 根据用户名获取用户。 */
    private User user(String username) {
        User user = users.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) throw new BusinessException(ResultCode.UNAUTHORIZED);
        return user;
    }
    /** 获取用户资料。 */
    @Override
    public Profile get(String username) { return profile(user(username)); }

    /** 将用户转换为用户资料。 */
    private Profile profile(User user) {
        return new Profile(user.getId().toString(), user.getUsername(), user.getNickname(),
                user.getAvatarFileId() == null ? null : "/api/media/avatars/" + user.getAvatarFileId());
    }

    /** 判断头像是否存在且属于指定用户。 */
    private boolean ownsAvatar(Long userId, String avatarId) {
        Long count = avatars.selectCount(new LambdaQueryWrapper<UserAvatar>()
                .eq(UserAvatar::getId, avatarId)
                .eq(UserAvatar::getUserId, userId));
        return count != null && count > 0;
    }

    /**
     * 更新用户资料。
     * @param username 当前用户
     * @param body 请求体
     * @return 更新后的用户资料
     */
    @Transactional
    @Override
    public Profile update(String username, JsonNode body) {
        if (!body.isObject() || (!body.has("nickname") && !body.has("avatarFileId")) ||
                body.properties().stream().anyMatch(e -> !e.getKey().equals("nickname") && !e.getKey().equals("avatarFileId")))
            throw new BusinessException(ResultCode.BAD_REQUEST, "请提供昵称或头像");
        User current = user(username);
        if (body.has("nickname")) {
            JsonNode value = body.get("nickname");
            if (!value.isTextual() || value.textValue().trim().isEmpty() || value.textValue().trim().length() > 32)
                throw new BusinessException(ResultCode.BAD_REQUEST, "昵称须为 1～32 位非空字符");
        }
        if (body.has("avatarFileId")) {
            JsonNode value = body.get("avatarFileId");
            if (!value.isNull() && (!value.isTextual() || value.textValue().length() > 64 ||
                    !ownsAvatar(current.getId(), value.textValue())))
                throw new BusinessException(ResultCode.BAD_REQUEST, "头像不存在或不属于当前用户");
        }
        // 仅更新请求明确提供的字段，允许显式清除头像。
        LambdaUpdateWrapper<User> update = new LambdaUpdateWrapper<User>()
                .eq(User::getId, current.getId())
                .set(User::getUpdatedAt, LocalDateTime.now(ZoneOffset.UTC));
        if (body.has("nickname")) {
            update.set(User::getNickname, body.get("nickname").textValue().trim());
        }
        if (body.has("avatarFileId")) {
            JsonNode value = body.get("avatarFileId");
            update.set(User::getAvatarFileId, value.isNull() ? null : value.textValue());
        }
        users.update(null, update);
        if (body.has("nickname")) current.setNickname(body.get("nickname").textValue().trim());
        if (body.has("avatarFileId")) current.setAvatarFileId(body.get("avatarFileId").isNull() ? null : body.get("avatarFileId").textValue());
        return profile(current);
    }

    /**
     * 上传头像。
     * @param username 当前用户
     * @param file 头像文件
     * @return 头像文件 ID 与 URL
     * @throws IOException 读取文件失败
     */
    @Override
    public Upload upload(String username, MultipartFile file) throws IOException {
        User current = user(username);
        if (file.isEmpty() || file.getSize() > 512 * 1024)
            throw new BusinessException(ResultCode.BAD_REQUEST, "头像大小须在 512KB 以内");
        byte[] bytes = file.getBytes();
        String type;
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new BusinessException(ResultCode.BAD_REQUEST, "请选择 PNG 或 JPEG 图片");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("png") && !format.equalsIgnoreCase("jpeg"))
                    throw new BusinessException(ResultCode.BAD_REQUEST, "请选择 PNG 或 JPEG 图片");
                if (reader.getWidth(0) > 4096 || reader.getHeight(0) > 4096 || reader.read(0) == null)
                    throw new BusinessException(ResultCode.BAD_REQUEST, "头像尺寸过大或图片无效");
                type = format.equalsIgnoreCase("png") ? "image/png" : "image/jpeg";
            } finally { reader.dispose(); }// 释放资源
        } catch (IOException e) { throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件无效"); }
        String id = UUID.randomUUID().toString();
        avatars.insert(new UserAvatar(id, current.getId(), type, bytes));
        return new Upload(id, "/api/media/avatars/" + id);
    }

    /**
     * 获取头像。
     * @param id 头像文件 ID
     * @return 头像文件的 MIME 类型与二进制数据
     */
    @Override
    public Avatar avatar(String id) {
        UserAvatar file = avatars.selectOne(new LambdaQueryWrapper<UserAvatar>()
                .select(UserAvatar::getContentType, UserAvatar::getData)
                .eq(UserAvatar::getId, id));
        if (file == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return new Avatar(file.getContentType(), file.getData());
    }

    /**
     * 获取卖家资料。
     * @param id 卖家 ID
     * @return 卖家资料
     */
    @Override
    public SellerDetailDTO getSeller(String id) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户 ID 须为正整数");
        }
        long userId;
        try {
            userId = Long.parseLong(id);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户 ID 超出有效范围");
        }
        if (userId <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户 ID 须为正整数");
        }
        User seller = users.selectOne(new LambdaQueryWrapper<User>()
                .select(User::getId, User::getNickname, User::getAvatarFileId)
                .eq(User::getId, userId));
        if (seller == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        return UserConvert.toSellerDetailDTO(seller);
    }

    /**
     * 获取当前用户商品列表。
     * @param name 当前用户
     * @param query 查询参数
     * @return 商品列表
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<GoodsListItemDTO> getMyGoods(String name, MyGoodsQueryDTO query) {
        // 1. 根据登录用户名 name 查出当前用户，取其 ID 作为卖家 ID。
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>()
                .eq(User::getUsername, name);
        User currentUser = users.selectOne(queryWrapper);
        if (currentUser == null) throw new BusinessException(ResultCode.USER_NOT_FOUND);
        long sellerId = currentUser.getId();
        // 2. 构造基础条件：seller_id 等于当前用户 ID，且 deleted_at 为空。
        LambdaQueryWrapper<Goods> baseQueryWrapper = new LambdaQueryWrapper<Goods>()
                .eq(Goods::getSellerId, sellerId)
                .isNull(Goods::getDeletedAt);
        // 3. 按 scope 限定范围：all 保留所有状态，showcase 排除 OFF_SHELF。
        if (query.getScope() != null) {
            switch (query.getScope()) {
                case "all":
                    break;
                case "showcase":
                    baseQueryWrapper.ne(Goods::getStatus, "OFF_SHELF");
                    break;
                default:
                    throw new BusinessException(ResultCode.BAD_REQUEST, "无效的 scope");
            }
        }
        // 4. 如果传入 status，在以上条件上追加状态匹配，让列表和总数使用相同的筛选条件。
        if (query.getStatus() != null) {
            baseQueryWrapper.eq(Goods::getStatus, query.getStatus());
        }
        // 5. 按创建时间倒序、商品 ID 倒序排列，再用 page 和 size 查询当前页。
        baseQueryWrapper.orderByDesc(Goods::getCreatedAt, Goods::getId);
        Page<Goods> page = goodsMapper.selectPage(new Page<>(query.getPage(), query.getSize()), baseQueryWrapper);

        // 6. 批量读取当前页商品的封面，结合卖家资料转为 GoodsListItemDTO；空页直接使用空列表。
        List<Goods> goodsList = page.getRecords();
        List<GoodsListItemDTO> records = List.of();
        if (!goodsList.isEmpty()) {
            List<Long> ids = goodsList.stream().map(Goods::getId).toList();
            Map<Long, String> covers = goodsMapper.selectCovers(ids).stream()
                    .collect(Collectors.toMap(GoodsMapper.CoverRow::goodsId, GoodsMapper.CoverRow::url));
            records = goodsList.stream().map(goods -> {
                String cover = covers.get(goods.getId());
                if (cover == null) {
                    throw new IllegalStateException("商品缺少封面，goodsId=" + goods.getId());
                }
                return GoodsConvert.toListItem(goods, currentUser, cover);
            }).toList();
        }

        // 7. 用商品列表、当前页码、每页条数、匹配总数和总页数组装 PageResponseDTO。
        return new PageResponseDTO<>(records, page.getCurrent(), page.getSize(), page.getTotal(), page.getPages());
    }
}
