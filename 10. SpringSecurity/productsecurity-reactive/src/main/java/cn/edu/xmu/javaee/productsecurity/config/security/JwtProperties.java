package cn.edu.xmu.javaee.productsecurity.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 签发和校验配置。
 */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        // HMAC-SHA256 签名密钥，长度至少为 32 字节。
        String secret,

        // JWT 签发者。
        String issuer,

        // JWT 有效期。
        Duration expiration,

        // 登录用户所属商铺或部门 ID；0 表示平台账号。
        Long departId
) {
}
