package com.zhf.mall.util;

import com.zhf.mall.config.JwtConfig;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.InvalidKeyException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;

/**
 * JWT 令牌工具类。
 * 通过 {@link ApplicationContextAware} 获取 Spring 容器中的 {@link JwtConfig}，
 * 提供包含唯一标识（jti）的令牌签发与严格声明校验能力。
 */
@Component
public class JwtUtil implements ApplicationContextAware {

    /** 静态持有的 Spring 上下文，供静态工具方法获取配置 Bean。 */
    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext context) {
        JwtUtil.context = context;
    }

    /** 获取当前容器中的 JWT 配置。 */
    public static JwtConfig getJwtConfig() {
        return context.getBean(JwtConfig.class);
    }

    /**
     * 为指定用户名签发 HS256 签名的 JWT 访问令牌。
     * 令牌内置随机 UUID 作为 {@code jti}，用于支持服务端登出撤销。
     *
     * @param username 登录用户名（写入 {@code sub} 声明）
     * @return 紧凑序列化后的 JWT 字符串
     */
    public static String createJwtToken(String username) {
        //获取JWT配置
        JwtConfig jwtConfig = getJwtConfig();
        //生成过期时间
        Date expirationDate = new Date(System.currentTimeMillis() + jwtConfig.getExpiration());
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8));
            return Jwts.builder()
                    .subject(username)
                    .id(UUID.randomUUID().toString())
                    .expiration(expirationDate)
                    .signWith(key, Jwts.SIG.HS256)
                    .compact();
        } catch (InvalidKeyException e) {
            throw new RuntimeException("生成JWT令牌失败" + e);
        }
    }

    /** 验证签名和有效期后返回声明；旧格式令牌没有 jti，不能用于撤销。 */
    public static Claims verify(String token) {
        SecretKey key = Keys.hmacShaKeyFor(getJwtConfig().getSecret().getBytes(StandardCharsets.UTF_8));
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        if (claims.getId() == null || claims.getId().isBlank()
                || claims.getSubject() == null || claims.getSubject().isBlank()
                || claims.getExpiration() == null) {
            throw new io.jsonwebtoken.MalformedJwtException("JWT 缺少必要声明");
        }
        return claims;
    }
}
