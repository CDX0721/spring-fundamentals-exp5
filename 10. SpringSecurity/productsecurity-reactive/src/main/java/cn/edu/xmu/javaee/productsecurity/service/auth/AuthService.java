package cn.edu.xmu.javaee.productsecurity.service.auth;

import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.service.auth.command.LoginCommand;
import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;
import cn.edu.xmu.javaee.productsecurity.service.user.AuthenticatedUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Objects;

/**
 * 响应式认证服务：使用 ReactiveAuthenticationManager（ReactiveUserDetailsService + BCrypt）
 * 校验用户名密码，认证成功后签发 JWT。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final ReactiveAuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * 登录：认证用户并签发访问令牌。
     *
     * @param command 登录凭据
     * @return 登录结果，包含 JWT 和用户展示信息
     */
    public Mono<LoginResult> login(LoginCommand command) {
        return authenticate(command).map(this::issueToken);
    }

    /**
     * 校验用户名和密码。
     *
     * <p>认证过程与 servlet 版一致：ReactiveAuthenticationManager 调用
     * ReactiveUserDetailsService 查询并解密用户，再用 PasswordEncoder 比对密码。</p>
     *
     * @param command 登录凭据
     * @return 认证成功的用户 Principal；失败时以 BadCredentialsException 结束
     */
    public Mono<AuthenticatedUserDetails> authenticate(LoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (!StringUtils.hasText(command.username()) || !StringUtils.hasText(command.password())) {
            return Mono.error(new BadCredentialsException("Invalid username or password"));
        }

        String username = command.username().trim();
        return this.authenticationManager.authenticate(
                        UsernamePasswordAuthenticationToken.unauthenticated(
                                username, command.password()))
                .map(Authentication::getPrincipal)
                .cast(AuthenticatedUserDetails.class)
                .doOnNext(AuthenticatedUserDetails::eraseCredentials)
                .doOnSubscribe(subscription -> log.debug("authenticate subscribe username={}", username))
                .doOnNext(user -> log.debug("authenticate success username={}", user.getUsername()))
                .doOnError(error -> log.debug("authenticate failed username={} error={}",
                        username, error.getMessage()));
    }

    /**
     * 使用认证成功的用户信息签发 JWT。
     *
     * @param user 已通过密码校验的用户
     * @return 登录结果，包含访问令牌和用户展示信息
     */
    private LoginResult issueToken(AuthenticatedUserDetails user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(jwtProperties.expiration());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("name", user.getName())
                .claim("departId", user.getDepartId())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new LoginResult(
                token,
                "Bearer",
                jwtProperties.expiration().toSeconds(),
                new LoginResult.UserInfo(user.getUsername(), user.getName(), user.getPhone()));
    }
}
