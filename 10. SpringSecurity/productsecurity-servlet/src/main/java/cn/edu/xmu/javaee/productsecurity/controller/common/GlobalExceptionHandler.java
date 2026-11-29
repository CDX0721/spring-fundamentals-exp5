package cn.edu.xmu.javaee.productsecurity.controller.common;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 将业务异常和参数异常统一转换为 errno/errmsg 响应。
 */
@Slf4j
@RestControllerAdvice
@org.springframework.core.annotation.Order(org.springframework.core.Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    // 处理 Service 层抛出的业务异常。
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException exception) {
        return error(exception.getErrno(), exception.getMessage());
    }

    // 处理登录用户名或密码错误。
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException exception) {
        return error(ReturnNo.AUTH_INVALID_ACCOUNT, null);
    }

    // 处理方法级权限校验失败。
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException exception) {
        return error(ReturnNo.AUTH_NO_RIGHT, null);
    }

    // 处理请求体字段校验失败。
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError == null ? null : fieldError.getDefaultMessage();
        return error(ReturnNo.FIELD_NOTVALID, message);
    }

    // 处理表单或参数绑定校验失败。
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String message = fieldError == null ? null : fieldError.getDefaultMessage();
        return error(ReturnNo.FIELD_NOTVALID, message);
    }

    // 处理无法解析的 JSON 请求体。
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(
            HttpMessageNotReadableException exception) {
        return error(ReturnNo.FIELD_NOTVALID, exception.getMessage());
    }

    // 处理数字格式错误。
    @ExceptionHandler(NumberFormatException.class)
    public ResponseEntity<ErrorResponse> handleNumberFormat(NumberFormatException exception) {
        return error(ReturnNo.FIELD_NOTVALID, exception.getMessage());
    }

    // 兜底处理未预期异常，避免向客户端暴露堆栈。
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception) {
        log.error("Unhandled exception", exception);
        return error(ReturnNo.INTERNAL_SERVER_ERR, null);
    }

    // 根据错误码创建统一错误响应。
    private ResponseEntity<ErrorResponse> error(ReturnNo code, String message) {
        String errmsg = message == null || message.isBlank() ? code.getMessage() : message;
        ErrorResponse body = new ErrorResponse(code.getErrNo(), errmsg);
        return ResponseEntity.status(httpStatus(code))
                .contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .body(body);
    }

    // 将课程工程的 ReturnNo 映射为 HTTP 状态码。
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


