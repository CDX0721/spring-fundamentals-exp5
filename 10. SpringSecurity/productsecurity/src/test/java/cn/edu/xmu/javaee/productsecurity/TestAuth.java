package cn.edu.xmu.javaee.productsecurity;

import cn.edu.xmu.javaee.core.util.JacksonUtil;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

/**
 * 测试登录辅助类，从真实登录接口获取 JWT。
 */
public final class TestAuth {

    public static final String USERNAME = "SG000001";
    public static final String PASSWORD = "123456";

    private TestAuth() {
    }

    public static String login(MockMvc mockMvc) throws Exception {
        String body = "{\"username\":\"" + USERNAME + "\",\"password\":\"" + PASSWORD + "\"}";
        String response = mockMvc.perform(MockMvcRequestBuilders.post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JacksonUtil.parseString(response, "accessToken");
    }
}

