package cn.edu.xmu.javaee.productsecurity.service.user.result;

/**
 * 通过完整性校验并解密后的用户数据。
 */
public record DecryptedUserResult(
        String username,
        String passwordHash,
        String name,
        String phone
) {
}
