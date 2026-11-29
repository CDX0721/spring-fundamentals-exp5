package cn.edu.xmu.javaee.productsecurity.service.auth.result;

/**
 * 登录认证的服务层输出。
 */
public record LoginResult(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    /**
     * 可返回给客户端的用户基本信息。
     */
    public record UserInfo(String username, String name, String phone) {
    }
}
