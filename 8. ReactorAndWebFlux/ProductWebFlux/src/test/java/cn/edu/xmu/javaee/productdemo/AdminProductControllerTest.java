package cn.edu.xmu.javaee.productdemo;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.hamcrest.CoreMatchers.is;

@SpringBootTest(classes = ProductDemoApplication.class)
@AutoConfigureMockMvc
public class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final static String DRAFT = "/shops/{shopId}/products";
    private final static String DRAFTID = "/shops/{shopId}/products/{id}";



    @Test
    public void getProducts() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(DRAFTID,2L, 1L)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.id", is(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("测试1")))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.originalPrice", is(100)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.originPlace", is("厦门")));
    }

    @Test
    public void getProductsGivenNonExistID() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(DRAFTID,2L, 11L)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_NOTEXIST.getErrNo())));
    }

    @Test
    public void getProductsGivenWrongShop() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(DRAFTID,4L, 1L)
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(MockMvcResultMatchers.status().isForbidden())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.RESOURCE_ID_OUTSCOPE.getErrNo())));
    }

}
