package cn.edu.xmu.javaee.productsecurity.controller.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 登录请求 DTO。
 */
public record LoginRequest(
        @NotBlank(message = "Username can not be blank") String username,
        @NotBlank(message = "Password can not be blank") String password
) {
}
