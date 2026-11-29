package cn.edu.xmu.javaee.productsecurity.service.user;

import cn.edu.xmu.javaee.productsecurity.mapper.UserPoMapper;
import cn.edu.xmu.javaee.productsecurity.mapper.po.AppUserPo;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 从加密用户表加载 Spring Security 登录用户。
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private final UserPoMapper userPoMapper;
    private final UserCryptoService userCryptoService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUserPo user = userPoMapper.findById(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        try {
            // 先验证整行摘要，再解密姓名和电话。
            DecryptedUserResult decrypted = userCryptoService.decryptAndVerify(user);
            return User.withUsername(decrypted.username())
                    .password(decrypted.passwordHash())
                    .build();
        } catch (BusinessException exception) {
            throw new UsernameNotFoundException("User record is invalid", exception);
        }
    }
}


