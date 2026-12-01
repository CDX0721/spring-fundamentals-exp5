package cn.edu.xmu.javaee.productsecurity.repository.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * 登录用户 R2DBC 持久化实体。
 */
@Table("app_user")
public record AppUserEntity(
        @Id String username,
        @Column("password_hash") String passwordHash,
        @Column("name_encrypted") String nameEncrypted,
        @Column("phone_encrypted") String phoneEncrypted,
        @Column("record_hmac") String recordHmac
) {
}
