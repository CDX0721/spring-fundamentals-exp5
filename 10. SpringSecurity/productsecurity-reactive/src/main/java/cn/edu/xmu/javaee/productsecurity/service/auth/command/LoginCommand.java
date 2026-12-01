package cn.edu.xmu.javaee.productsecurity.service.auth.command;

/**
 * 登录认证的服务层输入。
 */
public record LoginCommand(String username, String password) {
}
