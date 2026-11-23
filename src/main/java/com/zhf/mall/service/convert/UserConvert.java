package com.zhf.mall.service.convert;

import com.zhf.mall.dto.command.UserRegisterCommandDTO;
import com.zhf.mall.dto.response.UserLoginResponseDTO;
import com.zhf.mall.dto.response.UserRegisterResponseDTO;
import com.zhf.mall.entity.User;
import com.zhf.mall.dto.response.GoodsDetailDTO.SellerDetailDTO;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * 用户实体与认证/公开资料 DTO 之间的转换工具类。
 */
public class UserConvert {

    /** 公开卖家摘要；尚未接入的评级、公开时间和成交统计返回 null。 */
    public static SellerDetailDTO toSellerDetailDTO(User user) {
        String avatarUrl = user.getAvatarFileId() == null
                ? null : "/api/media/avatars/" + user.getAvatarFileId();
        return new SellerDetailDTO(user.getId().toString(), user.getNickname(), avatarUrl,
                null, null, null, null, null);
    }

    /**
     * 由注册参数构建待插入的用户实体。
     *
     * @param command         注册参数
     * @param encodedPassword 已哈希的密码
     * @return 待插入的用户实体
     */
    public static User toUserEntity(UserRegisterCommandDTO command, String encodedPassword) {
        User user = new User();
        user.setUsername(command.getUsername());
        user.setPasswordHash(encodedPassword);
        user.setNickname(command.getUsername()); // 昵称默认与用户名相同
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return user;
    }

    /**
     * 将登录成功的用户实体与签发的 JWT 组装为登录响应 DTO。
     *
     * @param user  登录用户实体
     * @param token 签发的 JWT 访问令牌
     * @return 登录响应 DTO
     */
    public static UserLoginResponseDTO toUserLoginResponseDTO(User user, String token) {
        return UserLoginResponseDTO.builder()
                .token(token)
                .userInfo(new UserRegisterResponseDTO(user.getId().toString(), user.getUsername()))
                .build();
    }
}
