package cn.edu.xmu.javaee.productsecurity.config.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 用户敏感数据加密和完整性校验密钥配置。
 */
@ConfigurationProperties(prefix = "security.user-data")
public record UserDataProperties(
        String aesKeyBase64,
        String hmacKeyBase64
) {
}
