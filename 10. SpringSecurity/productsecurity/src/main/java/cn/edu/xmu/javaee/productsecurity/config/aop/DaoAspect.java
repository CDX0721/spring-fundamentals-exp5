package cn.edu.xmu.javaee.productsecurity.config.aop;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 统一记录 DAO 调用，并将未分类的数据库异常转换为业务异常。
 */
@Aspect
@Component
@Slf4j
public class DaoAspect {

    // 拦截本工程 DAO 包中的公开方法。
    @Around("execution(public * cn.edu.xmu.javaee.productsecurity.dao..*.*(..))")
    public Object logDaoInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        // 记录 DAO 方法名和开始时间。
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();

        try {
            // 执行真实 DAO 方法。
            Object result = joinPoint.proceed();
            // 记录正常返回和耗时。
            log.debug("dao success: method={}, cost={}ms", method,
                    System.currentTimeMillis() - start);
            return result;
        } catch (BusinessException exception) {
            // 业务异常保持原错误码和消息。
            throw exception;
        } catch (Exception exception) {
            // 其他 DAO 异常记录日志并转换为内部服务错误。
            log.error("dao failed: method={}, cost={}ms", method,
                    System.currentTimeMillis() - start, exception);
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, exception.getMessage());
        }
    }
}
