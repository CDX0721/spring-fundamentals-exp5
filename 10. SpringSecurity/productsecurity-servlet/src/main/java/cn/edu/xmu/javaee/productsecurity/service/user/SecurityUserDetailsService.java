package cn.edu.xmu.javaee.productsecurity.service.user;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.mapper.UserPoMapper;
import cn.edu.xmu.javaee.productsecurity.mapper.po.AppUserPo;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 从加密用户表加载 Spring Security 登录用户。
 *
 * <p>用户记录只解密一次，并将姓名、电话和 departId 放入自定义 Principal，
 * 供后续 JWT 签发直接使用。</p>
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private final UserPoMapper userPoMapper;
    private final UserCryptoService userCryptoService;
    private final JwtProperties jwtProperties;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUserPo user = userPoMapper.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        try {
            // 校验整行 HMAC，并在此处完成唯一一次姓名、电话解密。
            DecryptedUserResult decrypted = userCryptoService.decryptAndVerify(user);
            return new AuthenticatedUserDetails(
                    decrypted.username(),
                    decrypted.passwordHash(),
                    decrypted.name(),
                    decrypted.phone(),
                    jwtProperties.departId());
        } catch (BusinessException exception) {
            throw new UsernameNotFoundException("User record is invalid", exception);
        }
    }
}
