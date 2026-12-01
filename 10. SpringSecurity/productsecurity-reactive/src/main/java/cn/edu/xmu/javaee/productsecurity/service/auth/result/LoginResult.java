package cn.edu.xmu.javaee.productsecurity.service.auth.result;

/**
 * 登录认证服务层结果。
 */
public record LoginResult(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    public record UserInfo(String username, String name, String phone) {
    }
}
