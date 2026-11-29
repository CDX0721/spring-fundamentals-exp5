package cn.edu.xmu.javaee.productsecurity.config.aop;

import cn.edu.xmu.javaee.core.model.UserToken;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * 通过 AOP 统一处理 Controller 用户上下文、traceId 和调用日志。
 */
@Aspect
@Component
@Order(10)
@Slf4j
public class ControllerAspect {

    // traceId 在 MDC 中的键名。
    private static final String TRACE_ID = "traceId";
    // 拦截所有 REST Controller 的公开方法。
    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object logControllerInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录方法名和开始时间。
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        // 生成或复用 traceId。
        String traceId = resolveTraceId();
        MDC.put(TRACE_ID, traceId);

        try {
            // 从 Spring Security 获取当前登录用户。
            String operator = currentOperator();
            log.debug("controller start: method={}, operator={}, traceId={}",
                    method, operator, traceId);
            // 执行真实 Controller 方法。
            Object result = joinPoint.proceed();
            // 记录正常返回和耗时。
            log.debug("controller success: method={}, cost={}ms, traceId={}",
                    method, System.currentTimeMillis() - start, traceId);
            return result;
        } catch (Throwable throwable) {
            // 记录异常后继续交给全局异常处理器。
            log.warn("controller failed: method={}, cost={}ms, traceId={}, error={}",
                    method, System.currentTimeMillis() - start, traceId, throwable.getMessage());
            throw throwable;
        } finally {
            // 清理当前线程的 traceId。
            MDC.remove(TRACE_ID);
        }
    }

    // 从 Spring Security 获取当前用户名。
    private String currentOperator() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof UserToken userToken) {
            return userToken.getName();
        }
        return "anonymous";
    }

    // 优先复用请求头 traceId，没有时自动生成。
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
