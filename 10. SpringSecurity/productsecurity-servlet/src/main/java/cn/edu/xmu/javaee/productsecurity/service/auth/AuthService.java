package cn.edu.xmu.javaee.productsecurity.service.auth;

import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.service.auth.command.LoginCommand;
import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;
import cn.edu.xmu.javaee.productsecurity.service.user.AuthenticatedUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;

/**
 * 校验用户名密码并签发 JWT。
 *
 * <p>用户记录在 SecurityUserDetailsService 中只解密一次，认证成功后
 * 直接使用 Authentication 中的 Principal 签发 Token。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * 认证用户并签发访问令牌。
     */
    public LoginResult login(LoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        // Spring Security 会调用 SecurityUserDetailsService 查询并解密用户，
        // 然后使用 BCrypt 校验原始密码。
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        command.username(), command.password()));

        if (!(authentication.getPrincipal() instanceof AuthenticatedUserDetails user)) {
            throw new BadCredentialsException("Invalid authenticated user principal");
        }

        return issueToken(user);
    }

    private LoginResult issueToken(AuthenticatedUserDetails user) {
        // 使用认证阶段得到的用户信息构建 JWT Claims，不再重复查询或解密用户。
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
                new LoginResult.UserInfo(
                        user.getUsername(), user.getName(), user.getPhone()));
    }
}

