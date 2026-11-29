package cn.edu.xmu.javaee.productsecurity.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 签发和校验配置。
 *
 * <p>对应 application.yaml 中的 {@code security.jwt} 配置节点。
 * 密钥、签发者、有效期和登录用户所属部门 ID 会在签发 JWT 时写入。</p>
 */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        // HMAC-SHA256 的签名密钥，长度至少为 32 字节。
        String secret,

        // JWT 的签发者，用于标识令牌由当前系统签发。
        String issuer,

        // JWT 的有效期，例如 1h 表示令牌签发后一小时过期。
        Duration expiration,

        // 登录用户所属商铺或部门 ID；0 表示平台账号，可跨商铺操作。
        Long departId
) {
}
