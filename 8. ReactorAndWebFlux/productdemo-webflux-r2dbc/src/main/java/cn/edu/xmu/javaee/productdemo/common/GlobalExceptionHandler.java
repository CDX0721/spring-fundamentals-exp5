package cn.edu.xmu.javaee.productdemo.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

import java.util.concurrent.TimeoutException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ApiMessages messages;

    public GlobalExceptionHandler(ApiMessages messages) {
        this.messages = messages;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse> handleBusiness(BusinessException exception) {
        ReturnNo code = exception.getReturnNo();
        return ApiResponses.of(code.status(), code, exception.getMessage(), null);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ApiResponse> handleBinding(WebExchangeBindException exception) {
        String message = exception.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElse(messages.get(ReturnNo.FIELD_NOTVALID));
        return ApiResponses.of(HttpStatus.BAD_REQUEST, ReturnNo.FIELD_NOTVALID, message, null);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public ResponseEntity<ApiResponse> handleInput(ServerWebInputException exception) {
        String message = exception.getReason() == null
                ? messages.get(ReturnNo.PARAMETER_MISSED)
                : exception.getReason();
        return ApiResponses.of(HttpStatus.BAD_REQUEST, ReturnNo.PARAMETER_MISSED, message, null);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse> handleConstraint(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(messages.get(ReturnNo.FIELD_NOTVALID));
        return ApiResponses.of(HttpStatus.BAD_REQUEST, ReturnNo.FIELD_NOTVALID, message, null);
    }

    @ExceptionHandler(TimeoutException.class)
    public ResponseEntity<ApiResponse> handleTimeout(TimeoutException exception) {
        log.warn("Reactive request timed out", exception);
        return ApiResponses.of(HttpStatus.GATEWAY_TIMEOUT, ReturnNo.SERVICE_TIMEOUT,
                messages.get(ReturnNo.SERVICE_TIMEOUT), null);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse> handleDataIntegrity(DataIntegrityViolationException exception) {
        return ApiResponses.of(HttpStatus.BAD_REQUEST, ReturnNo.FIELD_NOTVALID,
                messages.get(ReturnNo.FIELD_NOTVALID), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleUnexpected(Exception exception) {
        log.error("Unhandled request error", exception);
        return ApiResponses.of(HttpStatus.INTERNAL_SERVER_ERROR, ReturnNo.INTERNAL_SERVER_ERR,
                messages.get(ReturnNo.INTERNAL_SERVER_ERR), null);
    }
}