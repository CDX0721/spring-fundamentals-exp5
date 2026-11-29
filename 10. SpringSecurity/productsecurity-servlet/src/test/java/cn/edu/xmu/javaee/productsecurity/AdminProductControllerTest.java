//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.productsecurity;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.productsecurity.config.security.JwtProperties;
import cn.edu.xmu.javaee.productsecurity.controller.product.vo.ProductVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = ProductSecurityApplication.class)
@AutoConfigureMockMvc
@Transactional
public class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtProperties jwtProperties;

    private String bearerToken;

    @BeforeEach
    void login() throws Exception {
        bearerToken = TestAuth.login(mockMvc);
    }

    private static final String PRODUCTID = "/shops/{shopId}/products/{id}";
    private static final String PRODUCT = "/shops/{shopId}/products";

    @Test
    public void getProduct() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 10,1550)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", is("欢乐家久宝桃罐头")));
        //.andDo(MockMvcResultHandlers.print());

    }

    @Test
    public void searchProductByName() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCT,6).contentType("application/json;charset=UTF-8")
                        .param("name", "奥利奥缤纷双果味")
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(1))
                .andExpect(MockMvcResultMatchers.jsonPath("$[?(@.id== '%d' )].name", 1559).value("奥利奥缤纷双果味"));
        //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void searchProductByNameGivenWrongShopId() throws Exception {

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCT,2).contentType("application/json;charset=UTF-8")
                        .param("name", "奥")
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.length()").value(0));
        //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void createProduct() throws Exception {

        String body = "{\"name\":\"水果糖\",\"originalPrice\":100,\"weight\":807,\"barcode\":\"1234455\",\"unit\":\"盒\",\"originPlace\":\"长沙\"}";
        String ret = this.mockMvc.perform(MockMvcRequestBuilders.post(PRODUCT,2)
                        .content(body.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                //.andDo(MockMvcResultHandlers.print())
                .andReturn().getResponse().getContentAsString();

        ProductVo retObj = JacksonUtil.toObj(ret, ProductVo.class);

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 2, retObj.id()).header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", is("水果糖")));
        //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void modiProduct() throws Exception {

        String body = "{\"name\":\"奶糖\",\"originalPrice\":200}";
        this.mockMvc.perform(MockMvcRequestBuilders.put(PRODUCTID,1, 1580)
                        .content(body.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
                //.andDo(MockMvcResultHandlers.print());

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 1, 1580)
                .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", is("奶糖")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.originalPrice", is(200)));
                //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void modiProductGivenNonExistId() throws Exception {

        String body = "{\"name\":\"奶糖\",\"originalPrice\":200}";
        this.mockMvc.perform(MockMvcRequestBuilders.put(PRODUCTID, 2,158011)
                        .content(body.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
                //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void delProduct() throws Exception {

        this.mockMvc.perform(MockMvcRequestBuilders.delete(PRODUCTID, 1,1580)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isOk());
        //.andDo(MockMvcResultHandlers.print());

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 1,1580)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
        //.andDo(MockMvcResultHandlers.print());
    }

    @Test
    public void delProductGivenNonExistId() throws Exception {

        this.mockMvc.perform(MockMvcRequestBuilders.delete(PRODUCTID, 2,1580112)
                        .header("Authorization", "Bearer " + bearerToken))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
        //.andDo(MockMvcResultHandlers.print());
    }


    @Test
    public void adminEndpointRejectsDifferentDepartId() throws Exception {
        String token = tokenWithDepartId(9L);

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 10, 1550)
                        .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno",
                        is(ReturnNo.AUTH_NO_RIGHT.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
    }

    @Test
    public void adminEndpointAllowsMatchingDepartId() throws Exception {
        String token = tokenWithDepartId(10L);

        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 10, 1550)
                        .header("Authorization", "Bearer " + token))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.name", is("欢乐家久宝桃罐头")));
    }
    @Test
    public void adminEndpointRequiresLogin() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 10, 1550))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.AUTH_NEED_LOGIN.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
    }

    @Test
    public void adminEndpointRejectsInvalidToken() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(PRODUCTID, 10, 1550)
                        .header("Authorization", "{}"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json;charset=UTF-8"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.AUTH_INVALID_JWT.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errmsg").isNotEmpty());
    }
    private String tokenWithDepartId(long departId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(TestAuth.USERNAME)
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.expiration()))
                .claim("name", "薛峰")
                .claim("departId", departId)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}





