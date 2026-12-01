package cn.edu.xmu.javaee.productsecurity.controller.common;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeoutException;

/**
 * WebFlux 统一异常处理，所有失败响应仅包含 errno 和 errmsg。
 */
@Slf4j
@RestControllerAdvice
@Order(org.springframework.core.Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleBusiness(
            BusinessException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, exception.getErrno(), exception.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleAuthentication(
            AuthenticationException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, ReturnNo.AUTH_INVALID_ACCOUNT, null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleAccessDenied(
            AccessDeniedException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, ReturnNo.AUTH_NO_RIGHT, null));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleBinding(
            WebExchangeBindException exception,
            ServerWebExchange exchange) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError == null ? null : fieldError.getDefaultMessage();
        return Mono.just(error(exchange, ReturnNo.FIELD_NOTVALID, message));
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleInput(
            ServerWebInputException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, ReturnNo.FIELD_NOTVALID, exception.getReason()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleConstraint(
            ConstraintViolationException exception,
            ServerWebExchange exchange) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(null);
        return Mono.just(error(exchange, ReturnNo.FIELD_NOTVALID, message));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleDataIntegrity(
            DataIntegrityViolationException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, ReturnNo.FIELD_NOTVALID, null));
    }

    @ExceptionHandler(TimeoutException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleTimeout(
            TimeoutException exception,
            ServerWebExchange exchange) {
        return Mono.just(error(exchange, ReturnNo.INTERNAL_SERVER_ERR, "Request timed out"));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleUnexpected(
            Exception exception,
            ServerWebExchange exchange) {
        log.error("Unhandled reactive request exception", exception);
        return Mono.just(error(exchange, ReturnNo.INTERNAL_SERVER_ERR, null));
    }

    private ResponseEntity<ErrorResponse> error(
            ServerWebExchange exchange,
            ReturnNo code,
            String message) {
        Locale locale = resolveLocale(exchange);
        String fallback = messageSource.getMessage(
                code.getMessage(), null, code.getMessage(), locale);
        String errmsg = message == null || message.isBlank() ? fallback : message;
        return ResponseEntity.status(httpStatus(code))
                .contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .body(new ErrorResponse(code.getErrNo(), errmsg));
    }

    private Locale resolveLocale(ServerWebExchange exchange) {
        List<Locale> locales = exchange.getRequest().getHeaders().getAcceptLanguageAsLocales();
        return locales.stream()
                .filter(locale -> !"*".equals(locale.getLanguage()))
                .findFirst()
                .orElseGet(Locale::getDefault);
    }

    private HttpStatus httpStatus(ReturnNo code) {
        return switch (code) {
            case RESOURCE_ID_NOTEXIST -> HttpStatus.NOT_FOUND;
            case AUTH_INVALID_JWT, AUTH_JWT_EXPIRED, AUTH_INVALID_ACCOUNT,
                    AUTH_ID_NOTEXIST, AUTH_USER_FORBIDDEN, AUTH_NEED_LOGIN -> HttpStatus.UNAUTHORIZED;
            case AUTH_NO_RIGHT, RESOURCE_ID_OUTSCOPE, STATENOTALLOW -> HttpStatus.FORBIDDEN;
            case INCONSISTENT_DATA -> HttpStatus.CONFLICT;
            case INTERNAL_SERVER_ERR, APPLICATION_PARAM_ERR -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
    }
}
