package cn.edu.xmu.javaee.productsecurity.service.user;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.repository.UserRepository;
import cn.edu.xmu.javaee.productsecurity.repository.entity.AppUserEntity;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * 从加密用户表加载登录用户（WebFlux 版 UserDetailsService）。
 *
 * <p>用户记录只解密一次，并将姓名、电话和 departId 放入自定义 Principal，
 * 供之后签发 JWT 直接使用。</p>
 *
 * @author Ming Qiu
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements ReactiveUserDetailsService {

    private final UserRepository userRepository;
    private final UserCryptoService userCryptoService;
    private final JwtProperties jwtProperties;

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            return Mono.error(new UsernameNotFoundException("User not found"));
        }
        return this.userRepository.findById(username.trim())
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found")))
                .flatMap(user -> Mono.fromCallable(() -> toUserDetails(user))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    private UserDetails toUserDetails(AppUserEntity user) {
        try {
            // 校验整行 HMAC，并在此处完成唯一一次姓名、电话解密。
            DecryptedUserResult decrypted = this.userCryptoService.decryptAndVerify(user);
            return new AuthenticatedUserDetails(
                    decrypted.username(),
                    decrypted.passwordHash(),
                    decrypted.name(),
                    decrypted.phone(),
                    this.jwtProperties.departId());
        } catch (BusinessException exception) {
            throw new UsernameNotFoundException("User record is invalid", exception);
        }
    }
}
