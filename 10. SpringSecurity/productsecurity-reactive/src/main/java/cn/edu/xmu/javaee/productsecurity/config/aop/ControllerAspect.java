package cn.edu.xmu.javaee.productsecurity.config.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 通过 AOP 统一记录 WebFlux Controller 的订阅完成情况。
 *
 * <p>这里不阻塞等待 Mono/Flux，而是把日志动作挂到响应式信号链上。</p>
 */
@Aspect
@Component
@Order(10)
@Slf4j
public class ControllerAspect {

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object logControllerInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable throwable) {
            log.warn("controller invoke failed: method={}, error={}",
                    method, throwable.getMessage());
            throw throwable;
        }

        if (result instanceof Mono<?> mono) {
            return mono
                    .doOnSubscribe(subscription -> log.debug("controller subscribe: method={}", method))
                    .doOnError(error -> log.warn("controller failed: method={}, error={}",
                            method, error.getMessage()))
                    .doFinally(signal -> log.debug("controller mono finished: method={}, signal={}",
                            method, signal));
        }
        if (result instanceof Flux<?> flux) {
            return flux
                    .doOnSubscribe(subscription -> log.debug("controller subscribe: method={}", method))
                    .doOnError(error -> log.warn("controller failed: method={}, error={}",
                            method, error.getMessage()))
                    .doFinally(signal -> log.debug("controller flux finished: method={}, signal={}",
                            method, signal));
        }
        log.debug("controller completed synchronously: method={}", method);
        return result;
    }
}
