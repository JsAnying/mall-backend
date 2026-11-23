package com.zhf.mall.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录成功后的响应 DTO，包含 JWT 访问令牌与用户公开资料。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginResponseDTO {
    /** 签发的 JWT 访问令牌。 */
    private String token;
    /** 登录用户的公开基础资料。 */
    private UserRegisterResponseDTO userInfo;
}
