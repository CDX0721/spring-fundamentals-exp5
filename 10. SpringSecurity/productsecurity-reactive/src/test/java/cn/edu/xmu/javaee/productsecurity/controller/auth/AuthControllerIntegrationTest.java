package cn.edu.xmu.javaee.productsecurity.controller.auth;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.ProductSecurityReactiveApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * 登录接口集成测试：走完整的 Spring Security 过滤链和真实数据库。
 */
@SpringBootTest(
        classes = ProductSecurityReactiveApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class AuthControllerIntegrationTest {

    @Autowired
    private WebTestClient client;

    @Test
    void loginReturnsJwt() {
        this.client.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"SG000001","password":"123456"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.accessToken").isNotEmpty()
                .jsonPath("$.tokenType").isEqualTo("Bearer")
                .jsonPath("$.expiresIn").isNumber()
                .jsonPath("$.user.username").isEqualTo("SG000001");
    }

    @Test
    void loginWithWrongPasswordIsUnauthorized() {
        this.client.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"SG000001","password":"wrong-password"}
                        """)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(ReturnNo.AUTH_INVALID_ACCOUNT.getErrNo());
    }

    @Test
    void loginWithUnknownUserIsUnauthorized() {
        this.client.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"NO_SUCH_USER","password":"123456"}
                        """)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(ReturnNo.AUTH_INVALID_ACCOUNT.getErrNo());
    }

    @Test
    void loginWithBlankPasswordIsBadRequest() {
        this.client.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"SG000001","password":" "}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(ReturnNo.FIELD_NOTVALID.getErrNo());
    }
}
