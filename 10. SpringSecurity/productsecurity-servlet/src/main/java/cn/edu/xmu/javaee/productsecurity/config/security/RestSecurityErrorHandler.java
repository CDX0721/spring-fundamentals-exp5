package cn.edu.xmu.javaee.productsecurity.config.security;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 让 Spring Security 的 401/403 返回 errno/errmsg JSON。
 */
@Component
@RequiredArgsConstructor
public class RestSecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final MessageSource messageSource;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        ReturnNo code = StringUtils.hasText(authorization)
                ? ReturnNo.AUTH_INVALID_JWT : ReturnNo.AUTH_NEED_LOGIN;
        write(response, request, HttpServletResponse.SC_UNAUTHORIZED, code);
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        write(response, request, HttpServletResponse.SC_FORBIDDEN, ReturnNo.AUTH_NO_RIGHT);
    }

    private void write(HttpServletResponse response,
                       HttpServletRequest request,
                       int status,
                       ReturnNo code) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        String message = messageSource.getMessage(code.getMessage(), null, request.getLocale());
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JacksonUtil.toJson(new ReturnObject(code, message)));
    }
}
