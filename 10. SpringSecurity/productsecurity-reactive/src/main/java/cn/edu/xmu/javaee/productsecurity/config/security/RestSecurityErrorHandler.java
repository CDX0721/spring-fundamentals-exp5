package cn.edu.xmu.javaee.productsecurity.config.security;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.productsecurity.controller.common.ErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * 让 Spring Security 的 401/403 返回 errno/errmsg JSON。
 */
@Component
@RequiredArgsConstructor
public class RestSecurityErrorHandler
        implements ServerAuthenticationEntryPoint, ServerAccessDeniedHandler {

    private final MessageSource messageSource;

    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException exception) {
        String authorization = exchange.getRequest().getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        ReturnNo code = StringUtils.hasText(authorization)
                ? ReturnNo.AUTH_INVALID_JWT
                : ReturnNo.AUTH_NEED_LOGIN;
        return write(exchange, HttpStatus.UNAUTHORIZED, code);
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException exception) {
        return write(exchange, HttpStatus.FORBIDDEN, ReturnNo.AUTH_NO_RIGHT);
    }

    private Mono<Void> write(ServerWebExchange exchange, HttpStatus status, ReturnNo code) {
        List<Locale> locales = exchange.getRequest().getHeaders().getAcceptLanguageAsLocales();
        Locale locale = locales.isEmpty() ? Locale.getDefault() : locales.getFirst();
        String message = messageSource.getMessage(code.getMessage(), null, code.getMessage(), locale);
        byte[] payload = JacksonUtil.toJson(new ErrorResponse(code.getErrNo(), message))
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(
                MediaType.parseMediaType("application/json;charset=UTF-8"));
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(payload);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}

