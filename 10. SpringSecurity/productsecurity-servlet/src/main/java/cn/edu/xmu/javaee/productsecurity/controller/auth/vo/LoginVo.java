package cn.edu.xmu.javaee.productsecurity.controller.auth.vo;

import cn.edu.xmu.javaee.productsecurity.service.auth.result.LoginResult;

/**
 * 登录接口的响应 VO。
 */
public record LoginVo(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfoVo user
) {
    /**
     * 登录用户基本信息。
     */
    public record UserInfoVo(String username, String name, String phone) {
    }

    /**
     * 将 Service Result 转换为 Controller VO。
     */
    public static LoginVo from(LoginResult result) {
        return new LoginVo(
                result.accessToken(),
                result.tokenType(),
                result.expiresIn(),
                new UserInfoVo(
                        result.user().username(),
                        result.user().name(),
                        result.user().phone()));
    }
}
