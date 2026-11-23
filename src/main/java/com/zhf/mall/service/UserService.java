package com.zhf.mall.service;

import com.zhf.mall.dto.command.UserRegisterCommandDTO;
import com.zhf.mall.dto.response.UserLoginResponseDTO;
import com.zhf.mall.dto.response.UserRegisterResponseDTO;
import jakarta.validation.Valid;

/**
 * 用户认证业务接口，负责用户注册、登录签发令牌及登出撤销令牌。
 */
public interface UserService {

    /**
     * 注册用户，失败时抛出业务异常。
     *
     * @param command 注册参数
     * @return 注册成功的公开资料
     */
    UserRegisterResponseDTO register(UserRegisterCommandDTO command);

    /**
     * 用户登录，校验账号与密码后签发 JWT 访问令牌并返回公开资料。
     *
     * @param command 登录参数
     * @return 访问令牌与登录用户的公开资料
     */
    UserLoginResponseDTO login(@Valid UserRegisterCommandDTO command);

    /**
     * 用户登出，将当前令牌 ID 写入撤销表使其立即失效。
     *
     * @param tokenId   已验证的令牌编号（jti）
     * @param expiresAt 令牌过期时间
     */
    void logout(String tokenId, java.util.Date expiresAt);
}
