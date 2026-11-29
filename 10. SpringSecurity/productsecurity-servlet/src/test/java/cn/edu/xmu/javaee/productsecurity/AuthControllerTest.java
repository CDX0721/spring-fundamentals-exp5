package cn.edu.xmu.javaee.productsecurity;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.mapper.UserPoMapper;
import cn.edu.xmu.javaee.productsecurity.mapper.po.AppUserPo;
import cn.edu.xmu.javaee.productsecurity.service.user.UserCryptoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.hamcrest.CoreMatchers.not;

@SpringBootTest(classes = ProductSecurityApplication.class)
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserPoMapper userPoMapper;

    @Autowired
    private UserCryptoService userCryptoService;

    @Test
    void loginIssuesJwtForExcelUser() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"SG000001","password":"123456"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.accessToken", not(is(""))))
                .andExpect(MockMvcResultMatchers.jsonPath("$.tokenType", is("Bearer")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.user.username", is("SG000001")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.user.name", is("薛峰")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.user.phone", is("13976537502")));
    }

    @Test
    void loginRejectsWrongPassword() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"SG000001","password":"wrong"}
                                """))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno",
                        is(ReturnNo.AUTH_INVALID_ACCOUNT.getErrNo())));
    }

    @Test
    void initializationUsesUniquePasswordHashes() {
        assertEquals(userPoMapper.count(), userPoMapper.countDistinctPasswordHashes());
    }

    @Test
    void samePlaintextProducesDifferentEncryptedValues() {
        AppUserPo first = userCryptoService.protect(
                "test-user-1", "hash", "相同姓名", "13900000000");
        AppUserPo second = userCryptoService.protect(
                "test-user-2", "hash", "相同姓名", "13900000000");

        assertNotEquals(first.getNameEncrypted(), second.getNameEncrypted());
        assertNotEquals(first.getPhoneEncrypted(), second.getPhoneEncrypted());
        assertNotEquals(first.getRecordHmac(), second.getRecordHmac());
        assertEquals("相同姓名", userCryptoService.decryptAndVerify(first).name());
        assertEquals("13900000000", userCryptoService.decryptAndVerify(first).phone());
    }
}




