package cn.edu.xmu.javaee.productsecurity.mapper.po;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 登录用户持久化对象。密码只保存 BCrypt 哈希，姓名和电话只保存密文。
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
public class AppUserPo {

    @Id
    @Column(length = 64, nullable = false)
    private String username;

    @Column(name = "password_hash", length = 100, nullable = false)
    private String passwordHash;

    @Column(name = "name_encrypted", length = 1024, nullable = false)
    private String nameEncrypted;

    @Column(name = "phone_encrypted", length = 1024, nullable = false)
    private String phoneEncrypted;

    @Column(name = "record_hmac", length = 64, nullable = false)
    private String recordHmac;
}

