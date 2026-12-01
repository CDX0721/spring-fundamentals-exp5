package cn.edu.xmu.javaee.productsecurity.service.auth;

import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.repository.UserRepository;
import cn.edu.xmu.javaee.productsecurity.repository.entity.AppUserEntity;
import cn.edu.xmu.javaee.productsecurity.service.auth.command.LoginCommand;
import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;
import cn.edu.xmu.javaee.productsecurity.service.user.UserCryptoService;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;
import java.util.Objects;

/**
 * 响应式认证服务：校验数据库用户、BCrypt 密码和记录 HMAC，然后签发 JWT。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserCryptoService userCryptoService;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public Mono<LoginResult> login(LoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return userRepository.findById(command.username())
                .switchIfEmpty(Mono.error(new BadCredentialsException("Invalid username or password")))
                .flatMap(user -> authenticate(user, command.password())
                        .subscribeOn(Schedulers.boundedElastic()))
                .map(this::issueToken)
                .doOnSubscribe(subscription -> log.debug("login subscribe username={}", command.username()))
                .doOnNext(result -> log.debug("login success username={}", result.user().username()))
                .doFinally(signal -> log.debug("login finished username={} signal={}",
                        command.username(), signal));
    }

    private Mono<DecryptedUserResult> authenticate(AppUserEntity user, String rawPassword) {
        return Mono.fromCallable(() -> {
            DecryptedUserResult decrypted = userCryptoService.decryptAndVerify(user);
            if (!passwordEncoder.matches(rawPassword, decrypted.passwordHash())) {
                throw new BadCredentialsException("Invalid username or password");
            }
            return decrypted;
        });
    }

    private LoginResult issueToken(DecryptedUserResult decrypted) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.expiration());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(decrypted.username())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("name", decrypted.name())
                .claim("departId", jwtProperties.departId())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResult(
                token,
                "Bearer",
                jwtProperties.expiration().toSeconds(),
                new LoginResult.UserInfo(decrypted.username(), decrypted.name(), decrypted.phone()));
    }
}


