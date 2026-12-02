package cn.edu.xmu.javaee.productsecurity.service.user;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.repository.UserRepository;
import cn.edu.xmu.javaee.productsecurity.repository.entity.AppUserEntity;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 响应式 UserDetailsService 单元测试：不依赖数据库。
 */
class SecurityUserDetailsServiceTest {

    private static final AppUserEntity USER = new AppUserEntity(
            "SG000001", "$2a$10$hash", "encrypted-name", "encrypted-phone", "hmac");

    private static final DecryptedUserResult DECRYPTED = new DecryptedUserResult(
            "SG000001", "$2a$10$hash", "张三", "13800000000");

    private final UserRepository userRepository = mock(UserRepository.class);

    private final UserCryptoService userCryptoService = mock(UserCryptoService.class);

    private final SecurityUserDetailsService service = new SecurityUserDetailsService(
            userRepository,
            userCryptoService,
            new JwtProperties("secret-key", "productsecurity-reactive",
                    Duration.ofHours(1), 0L));

    @Test
    void findByUsernameReturnsDecryptedUserDetails() {
        when(this.userRepository.findById("SG000001")).thenReturn(Mono.just(USER));
        when(this.userCryptoService.decryptAndVerify(USER)).thenReturn(DECRYPTED);

        StepVerifier.create(this.service.findByUsername("SG000001"))
                .assertNext(userDetails -> {
                    AuthenticatedUserDetails details =
                            (AuthenticatedUserDetails) userDetails;
                    assertEquals("SG000001", details.getUsername());
                    assertEquals("$2a$10$hash", details.getPassword());
                    assertEquals("张三", details.getName());
                    assertEquals("13800000000", details.getPhone());
                    assertEquals(0L, details.getDepartId());
                })
                .verifyComplete();
    }

    @Test
    void findByUsernameRejectsUnknownUser() {
        when(this.userRepository.findById("NO_SUCH_USER")).thenReturn(Mono.empty());

        StepVerifier.create(this.service.findByUsername("NO_SUCH_USER"))
                .expectError(UsernameNotFoundException.class)
                .verify();
    }

    @Test
    void findByUsernameRejectsTamperedUserRecord() {
        when(this.userRepository.findById("SG000001")).thenReturn(Mono.just(USER));
        when(this.userCryptoService.decryptAndVerify(USER))
                .thenThrow(new BusinessException(ReturnNo.AUTH_USER_FORBIDDEN));

        StepVerifier.create(this.service.findByUsername("SG000001"))
                .expectError(UsernameNotFoundException.class)
                .verify();
    }

    @Test
    void eraseCredentialsClearsOnlyPasswordHash() {
        AuthenticatedUserDetails details = new AuthenticatedUserDetails(
                "SG000001", "$2a$10$hash", "张三", "13800000000", 0L);

        details.eraseCredentials();

        assertNull(details.getPassword());
        assertEquals("SG000001", details.getUsername());
        assertEquals("张三", details.getName());
    }
}
