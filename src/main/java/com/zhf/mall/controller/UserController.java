package com.zhf.mall.controller;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import com.zhf.mall.common.Result;
import com.zhf.mall.dto.command.UserRegisterCommandDTO;
import com.zhf.mall.dto.response.UserLoginResponseDTO;
import com.zhf.mall.dto.response.UserRegisterResponseDTO;
import com.zhf.mall.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import io.jsonwebtoken.Claims;

/** 用户接口，只负责接收请求、调用业务层及包装返回结果。 */
@RestController
@RequestMapping("/api/auth")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 注册新用户，不直接返回数据库实体或签发登录令牌。
     *
     * @param command 用户名和密码
     * @return 新用户的公开资料
     */
    @PostMapping("/register")
    public Result<UserRegisterResponseDTO> register(@Valid @RequestBody UserRegisterCommandDTO command) {
        return Result.success(userService.register(command));
    }

    /**
     * 用户登录，校验凭据后签发 JWT 访问令牌并返回用户公开资料。
     *
     * @param command 用户名和密码
     * @return 登录令牌与用户公开资料
     */
    @PostMapping("/login")
    public Result<UserLoginResponseDTO> login(@Valid @RequestBody UserRegisterCommandDTO command) {
        return Result.success(userService.login(command));
    }

    /**
     * 用户登出，从当前认证上下文提取令牌声明并将其 jti 写入撤销表。
     *
     * @param authentication 当前已认证的主体信息（details 中保存了 JWT Claims）
     * @return 无业务数据的成功响应
     */
    @PostMapping("/logout")
    public Result<Void> logout(Authentication authentication) {
        Claims claims = (Claims) authentication.getDetails();
        userService.logout(claims.getId(), claims.getExpiration());
        return Result.success();
    }
}
