package cn.edu.xmu.javaee.productsecurity.config.security;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.ProductSecurityApplication;
import cn.edu.xmu.javaee.productsecurity.TestAuth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = ProductSecurityApplication.class)
@AutoConfigureMockMvc
@Transactional
class SecurityRouteTest {

    @Autowired
    private MockMvc mockMvc;

    private String bearerToken;

    @BeforeEach
    void login() throws Exception {
        bearerToken = TestAuth.login(mockMvc);
    }

    @Test
    void publicProductEndpointDoesNotRequireLogin() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/products/1550"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"));
    }

    @Test
    void adminEndpointRequiresValidJwt() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/10/products/1550"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno",
                        is(ReturnNo.AUTH_NEED_LOGIN.getErrNo())));
    }

    @Test
    void adminEndpointAcceptsJwt() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/10/products/1550")
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"));
    }

    @Test
    void adminEndpointRejectsInvalidJwt() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/shops/10/products/1550")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno",
                        is(ReturnNo.AUTH_INVALID_JWT.getErrNo())));
    }
}

