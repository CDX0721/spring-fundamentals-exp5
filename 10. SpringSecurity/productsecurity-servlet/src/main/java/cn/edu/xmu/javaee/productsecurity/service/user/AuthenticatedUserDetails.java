package cn.edu.xmu.javaee.productsecurity.service.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 认证成功后的登录用户 Principal。
 *
 * <p>保存一次解密得到的姓名和电话，供 AuthService 签发 JWT 时直接使用。
 * 密码哈希在认证完成后由 Spring Security 调用 eraseCredentials() 清除。</p>
 */
@Getter
@AllArgsConstructor
@ToString(exclude = {"passwordHash", "phone"})
public final class AuthenticatedUserDetails implements UserDetails, CredentialsContainer {

    private final String username;
    private String passwordHash;
    private final String name;
    private final String phone;
    private final Long departId;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    /**
     * UserDetails 要求的方法名是 getPassword，而字段名是 passwordHash，
     * Lombok 无法自动生成对应名称，因此该方法必须保留。
     */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public void eraseCredentials() {
        this.passwordHash = null;
    }
}

