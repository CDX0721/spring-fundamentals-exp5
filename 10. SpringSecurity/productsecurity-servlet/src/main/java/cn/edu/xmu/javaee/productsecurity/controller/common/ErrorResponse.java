package cn.edu.xmu.javaee.productsecurity.controller.common;

/**
 * 统一错误响应，仅包含错误码和错误信息。
 */
public record ErrorResponse(int errno, String errmsg) {
}
