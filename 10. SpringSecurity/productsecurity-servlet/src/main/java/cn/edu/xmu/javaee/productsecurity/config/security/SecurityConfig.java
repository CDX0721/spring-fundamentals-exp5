package cn.edu.xmu.javaee.productsecurity.config.security;

import cn.edu.xmu.javaee.core.model.UserToken;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Date;
import java.util.List;

/**
 * JWT 登录、公开接口和管理端接口安全配置。
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * 构建 Spring Security 的 HTTP 安全过滤链。
     *
     * <p>该过滤链负责处理 JWT Bearer Token、公开接口放行、管理端认证、
     * 401/403 错误响应以及无状态 Session 策略。</p>
     *
     * @param http Spring Security 提供的 HTTP 安全配置入口
     * @param securityErrorHandler 统一的认证失败和权限不足响应处理器
     * @return 构建完成的安全过滤链
     * @throws Exception 安全配置构建失败时抛出
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RestSecurityErrorHandler securityErrorHandler) throws Exception {
        http
                // 前后端分离接口使用 JWT，不依赖 Cookie 会话，因此关闭 CSRF 防护。
                // 如果以后改用 Cookie 保存认证信息，应重新开启 CSRF。
                .csrf(AbstractHttpConfigurer::disable)

                // 开启 CORS，并复用工程中定义的跨域配置。
                // 允许前端开发服务器直接访问后端接口。
                .cors(Customizer.withDefaults())

                // 不创建也不使用 HttpSession，每个请求都由 JWT 独立完成认证。
                // 这样可以保持 REST API 无状态，便于横向扩展。
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 按请求路径配置访问规则。规则从上到下匹配，先匹配的规则优先。
                .authorizeHttpRequests(authorize -> authorize
                        // 登录接口必须匿名可访问，否则用户无法取得 JWT。
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()

                        // 顾客端商品查询属于公开接口，无需登录即可访问。
                        .requestMatchers(HttpMethod.GET, "/products", "/products/**").permitAll()

                        // 管理端商品接口要求请求已经通过 JWT 认证。
                        // 具体权限短码和商铺范围由 Controller 上的 hasPermission 校验。
                        .requestMatchers("/shops/**").authenticated()

                        // 其他未显式声明的路径默认放行。
                        // 如需新增受保护接口，应在前面补充明确的访问规则。
                        .anyRequest().permitAll())

                // 统一处理未认证和权限不足异常。
                // 未登录返回 401，已登录但无权限返回 403。
                .exceptionHandling(exception -> exception
                        // 未认证或 Token 无效时的处理入口。
                        .authenticationEntryPoint(securityErrorHandler)
                        // 已认证但权限不足时的处理入口。
                        .accessDeniedHandler(securityErrorHandler))

                // 启用 OAuth2 Resource Server 的 JWT 支持。
                // 系统没有使用 OAuth2 授权服务器，这里仅使用标准 Bearer JWT 校验能力。
                .oauth2ResourceServer(resourceServer -> resourceServer
                        // 配置 JWT 认证转换器：
                        // 1. 校验 JWT 签名和有效期；
                        // 2. 读取 name、departId 等 Claims；
                        // 3. 创建 UserToken Principal；
                        // 4. 授予 PC、PR、PS、PU、PD 权限短码。
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtAuthenticationTokenConverter()))
                        // JWT 缺失、格式错误或过期时返回统一的 401 JSON。
                        .authenticationEntryPoint(securityErrorHandler)
                        // JWT 有效但接口权限不足时返回统一的 403 JSON。
                        .accessDeniedHandler(securityErrorHandler))

                // 系统使用 Bearer JWT，不启用 HTTP Basic 用户名密码认证。
                // 避免客户端在每次请求中重复发送用户名和密码。
                .httpBasic(AbstractHttpConfigurer::disable)

                // 不启用浏览器表单登录，不生成默认登录页面和 Session。
                .formLogin(AbstractHttpConfigurer::disable)

                // 无状态 JWT 认证不需要 Spring Security 的 Session 退出流程。
                // 客户端通过删除本地 Token 完成退出。
                .logout(AbstractHttpConfigurer::disable);

        // 根据以上规则创建并返回 SecurityFilterChain。
        return http.build();
    }

    // 将已验证 JWT 的 Claims 转换为项目现有的 UserToken Principal。
    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationTokenConverter() {
        return jwt -> {
            String name = jwt.getClaimAsString("name");
            Object departIdClaim = jwt.getClaim("departId");
            Long departId = departIdClaim instanceof Number number
                    ? number.longValue()
                    : 0L;
            UserToken user = new UserToken(null, name, departId, 1);
            if (jwt.getExpiresAt() != null) {
                user.setExpireTime(Date.from(jwt.getExpiresAt()));
            }
            // 登录成功后统一授予全部业务权限短码；本项目仅使用 hasPermission。
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                    user,
                    null,
                    List.of(
                            new SimpleGrantedAuthority(
                                    AuthenticatedUserPermissionEvaluator.PRODUCT_CREATE),
                            new SimpleGrantedAuthority(
                                    AuthenticatedUserPermissionEvaluator.PRODUCT_READ),
                            new SimpleGrantedAuthority(
                                    AuthenticatedUserPermissionEvaluator.PRODUCT_SEARCH),
                            new SimpleGrantedAuthority(
                                    AuthenticatedUserPermissionEvaluator.PRODUCT_MODIFY),
                            new SimpleGrantedAuthority(
                                    AuthenticatedUserPermissionEvaluator.PRODUCT_DELETE)));
            // 保存登录用户名，供日志 MDC 记录稳定的用户标识。
            authentication.setDetails(jwt.getSubject());
            return authentication;
        };
    }

    // BCrypt 用于密码哈希和登录校验。
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 使用数据库用户服务和 BCrypt 创建认证管理器。
    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}







