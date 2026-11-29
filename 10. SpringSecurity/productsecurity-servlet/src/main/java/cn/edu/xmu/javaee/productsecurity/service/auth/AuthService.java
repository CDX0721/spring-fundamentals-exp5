package cn.edu.xmu.javaee.productsecurity.service.auth;

import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.mapper.UserPoMapper;
import cn.edu.xmu.javaee.productsecurity.mapper.po.AppUserPo;
import cn.edu.xmu.javaee.productsecurity.service.auth.command.LoginCommand;
import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;
import cn.edu.xmu.javaee.productsecurity.service.user.UserCryptoService;
import cn.edu.xmu.javaee.productsecurity.service.user.result.DecryptedUserResult;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
 * <p>Service 接收 LoginCommand，返回 LoginResult，不依赖 Controller DTO。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserPoMapper userPoMapper;
    private final UserCryptoService userCryptoService;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * 认证用户并签发访问令牌。
     */
    public LoginResult login(LoginCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        // 使用 Spring Security 校验 BCrypt 密码。
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                command.username(), command.password()));

        // 加载并校验用户记录完整性。
        AppUserPo user = userPoMapper.findById(command.username()).orElseThrow();
        DecryptedUserResult decrypted = userCryptoService.decryptAndVerify(user);

        // 构建 JWT 标准声明和必要业务声明。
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

        return new LoginResult(token, "Bearer",
                jwtProperties.expiration().toSeconds(),
                new LoginResult.UserInfo(decrypted.username(), decrypted.name(), decrypted.phone()));
    }
}


