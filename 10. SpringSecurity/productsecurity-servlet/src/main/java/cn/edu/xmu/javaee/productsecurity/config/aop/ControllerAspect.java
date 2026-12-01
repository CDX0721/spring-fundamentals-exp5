package cn.edu.xmu.javaee.productsecurity.config.aop;

import cn.edu.xmu.javaee.core.model.UserToken;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * 通过 AOP 统一处理 Controller 的 traceId、登录用户 MDC 和调用日志。
 */
@Aspect
@Component
@Order(10)
@Slf4j
public class ControllerAspect {

    private static final String TRACE_ID = "traceId";
    private static final String USER_ID = "userId";
    private static final String USER_NAME = "userName";
    private static final String DEPART_ID = "departId";

    /**
     * 拦截所有 REST Controller 的公开方法。
     */
    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object logControllerInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        String traceId = resolveTraceId();

        MDC.put(TRACE_ID, traceId);
        putLoginUserContext();

        try {
            log.debug("controller start: method={}", method);
            Object result = joinPoint.proceed();
            log.debug("controller success: method={}, cost={}ms",
                    method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable throwable) {
            log.warn("controller failed: method={}, cost={}ms, error={}",
                    method, System.currentTimeMillis() - start, throwable.getMessage());
            throw throwable;
        } finally {
            clearMdc();
        }
    }

    /**
     * 将当前登录用户的 ID、姓名和所属商铺 ID 写入 MDC。
     *
     * <p>当前 app_user 以用户名为主键，因此 JWT subject 作为 userId。
     * 不记录密码、手机号或 JWT。</p>
     */
    private void putLoginUserContext() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        if (authentication.getDetails() instanceof String userId
                && StringUtils.hasText(userId)) {
            MDC.put(USER_ID, userId);
        }
        if (authentication.getPrincipal() instanceof UserToken userToken) {
            if (StringUtils.hasText(userToken.getName())) {
                MDC.put(USER_NAME, userToken.getName());
            }
            if (userToken.getDepartId() != null) {
                MDC.put(DEPART_ID, userToken.getDepartId().toString());
            }
        }
    }

    /**
     * 清理当前请求写入的 MDC，避免线程池复用时日志串线。
     */
    private void clearMdc() {
        MDC.remove(TRACE_ID);
        MDC.remove(USER_ID);
        MDC.remove(USER_NAME);
        MDC.remove(DEPART_ID);
    }

    /**
     * 优先复用请求头 traceId，没有时自动生成。
     */
    private String resolveTraceId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String traceId = request.getHeader(TRACE_ID);
            if (StringUtils.hasText(traceId)) {
                return traceId;
            }
        }
        return UUID.randomUUID().toString().replace("-", "");
    }
}
