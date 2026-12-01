package cn.edu.xmu.javaee.productsecurity.controller.auth.vo;

import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;

/**
 * 登录接口响应 VO。
 */
public record LoginVo(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfoVo user
) {
    public record UserInfoVo(String username, String name, String phone) {
    }

    public static LoginVo from(LoginResult result) {
        return new LoginVo(
                result.accessToken(),
                result.tokenType(),
                result.expiresIn(),
                new UserInfoVo(result.user().username(), result.user().name(), result.user().phone()));
    }
}
