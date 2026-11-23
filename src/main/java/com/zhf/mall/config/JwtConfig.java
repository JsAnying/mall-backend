package com.zhf.mall.config;

import lombok.Data;
import lombok.ToString;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
    @ToString.Exclude
    private String secret;

    @PostConstruct
    void checkSigningKey() {
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("请配置至少 32 个 UTF-8 字节的 JWT_SECRET");
        }
    }
    private long expiration;// 访问令牌有效期（毫秒）
    private long refreshExpiration;// 刷新令牌有效期（毫秒）
    private String issuer;// 签发者标识
    private String tokenPrefix;// 令牌前缀
    private String headerString;// 头字符串
}
