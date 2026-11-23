package com.zhf.mall.config;

import lombok.Data;
import lombok.ToString;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性绑定类，对应配置文件中的 {@code jwt.*} 配置项。
 * 启动时强制校验签名密钥字节长度，防止使用弱密钥或空密钥启动服务。
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /** HS256 签名密钥，排除在 toString 输出之外以防日志泄露。 */
    @ToString.Exclude
    private String secret;

    /** 启动阶段校验签名密钥：HS256 算法要求密钥至少 256 位（32 个 UTF-8 字节）。 */
    @PostConstruct
    void checkSigningKey() {
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("请配置至少 32 个 UTF-8 字节的 JWT_SECRET");
        }
    }

    /** 访问令牌有效期（毫秒）。 */
    private long expiration;

    /** 刷新令牌有效期（毫秒）。 */
    private long refreshExpiration;

    /** 签发者标识（对应 JWT 的 iss 声明）。 */
    private String issuer;

    /** 认证头中的令牌前缀（如 "Bearer "）。 */
    private String tokenPrefix;

    /** 携带令牌的 HTTP 请求头名称（如 "Authorization"）。 */
    private String headerString;
}
