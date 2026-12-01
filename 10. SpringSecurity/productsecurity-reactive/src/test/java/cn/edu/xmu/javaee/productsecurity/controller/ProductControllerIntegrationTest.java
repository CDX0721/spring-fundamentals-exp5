package cn.edu.xmu.javaee.productsecurity.controller;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.productsecurity.ProductSecurityReactiveApplication;
import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.controller.product.vo.ProductVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        classes = ProductSecurityReactiveApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ProductControllerIntegrationTest {

    private static final long PRODUCT_ID = 1550L;
    private static final long PRODUCT_SHOP_ID = 10L;
    private static final String USERNAME = "SG000001";
    private static final String PASSWORD = "123456";

    @Autowired
    private WebTestClient client;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtProperties jwtProperties;

    private String bearerToken;

    @BeforeEach
    void login() {
        EntityExchangeResult<String> result = client.post()
                .uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"username":"SG000001","password":"123456"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult();
        bearerToken = JacksonUtil.parseString(result.getResponseBody(), "accessToken");
        assertNotNull(bearerToken);
    }

    @Test
    void publicProductDoesNotRequireLogin() {
        client.get().uri("/products/{id}", PRODUCT_ID)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$.name").isNotEmpty()
                .jsonPath("$.otherProduct").isArray();
    }

    @Test
    void adminProductRequiresLogin() {
        client.get().uri("/shops/{shopId}/products/{id}", PRODUCT_SHOP_ID, PRODUCT_ID)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(ReturnNo.AUTH_NEED_LOGIN.getErrNo());
    }

    @Test
    void loginUserCanReadAdminProduct() {
        client.get().uri("/shops/{shopId}/products/{id}", PRODUCT_SHOP_ID, PRODUCT_ID)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID)
                .jsonPath("$.shopId").isEqualTo(PRODUCT_SHOP_ID);
    }

    @Test
    void differentDepartIdIsForbidden() {
        String token = tokenWithDepartId(9L);

        client.get().uri("/shops/{shopId}/products/{id}", PRODUCT_SHOP_ID, PRODUCT_ID)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(ReturnNo.AUTH_NO_RIGHT.getErrNo());
    }

    @Test
    void matchingDepartIdIsAllowed() {
        String token = tokenWithDepartId(PRODUCT_SHOP_ID);

        client.get().uri("/shops/{shopId}/products/{id}", PRODUCT_SHOP_ID, PRODUCT_ID)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(PRODUCT_ID);
    }

    @Test
    void createModifyAndDeleteProduct() {
        String createBody = """
                {
                  "name":"reactive-test-product",
                  "originalPrice":100,
                  "weight":10,
                  "barcode":"6900000000999",
                  "unit":"box",
                  "originPlace":"Xiamen"
                }
                """;
        EntityExchangeResult<String> createdResult = client.post()
                .uri("/shops/{shopId}/products", 2L)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createBody)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class)
                .returnResult();

        ProductVo created = JacksonUtil.toObj(createdResult.getResponseBody(), ProductVo.class);
        assertNotNull(created);
        assertNotNull(created.id());
        assertEquals(2L, created.shopId());

        client.put().uri("/shops/{shopId}/products/{id}", 2L, created.id())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"name":"reactive-test-product-updated","originalPrice":200}
                        """)
                .exchange()
                .expectStatus().isOk();

        client.get().uri("/shops/{shopId}/products/{id}", 2L, created.id())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("reactive-test-product-updated")
                .jsonPath("$.originalPrice").isEqualTo(200);

        client.delete().uri("/shops/{shopId}/products/{id}", 2L, created.id())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .exchange()
                .expectStatus().isOk();

        client.get().uri("/shops/{shopId}/products/{id}", 2L, created.id())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .exchange()
                .expectStatus().isNotFound();
    }

    private String tokenWithDepartId(long departId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(USERNAME)
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.expiration()))
                .claim("name", "薛峰")
                .claim("departId", departId)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}

