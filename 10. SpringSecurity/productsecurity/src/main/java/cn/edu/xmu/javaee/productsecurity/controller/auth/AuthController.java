package cn.edu.xmu.javaee.productsecurity.controller.auth;

import cn.edu.xmu.javaee.productsecurity.controller.auth.dto.LoginRequest;
import cn.edu.xmu.javaee.productsecurity.controller.auth.vo.LoginVo;
import cn.edu.xmu.javaee.productsecurity.service.auth.AuthService;
import cn.edu.xmu.javaee.productsecurity.service.auth.command.LoginCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户登录和 JWT 签发接口。
 */
@RestController
@RequestMapping(value = "/auth", produces = "application/json;charset=UTF-8")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginVo login(@Valid @RequestBody LoginRequest request) {
        return LoginVo.from(authService.login(
                new LoginCommand(request.username(), request.password())));
    }
}
