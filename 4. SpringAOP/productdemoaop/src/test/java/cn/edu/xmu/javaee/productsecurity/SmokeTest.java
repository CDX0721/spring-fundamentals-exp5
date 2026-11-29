//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.productsecurity;

import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.productsecurity.service.vo.CustomerProductVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static org.hamcrest.CoreMatchers.is;

/**
 * 商品服务冒烟测试
 *
 * 目的：用最少的用例、最短的路径确认每个接口都能"打通"，
 *      只校验HTTP状态码和errno，不做字段级断言，便于部署后快速回归。
 *
 * 运行方式：mvn test -Dtest=SmokeTest
 *
 * @author Ming Qiu
 */
@SpringBootTest(classes = ProductDemoAOPApplication.class)
@AutoConfigureMockMvc
@Transactional
public class SmokeTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String CUSTOMER_PRODUCTID = "/products/{id}";
    private static final String CUSTOMER_PRODUCT = "/products";
    private static final String ADMIN_PRODUCTID = "/shops/{shopId}/products/{id}";
    private static final String ADMIN_PRODUCT = "/shops/{shopId}/products";

    /**
     * 冒烟点1：顾客端按id查询商品
     */
    @Test
    public void smokeCustomerGetProductById() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(CUSTOMER_PRODUCTID, 1550))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点2：顾客端按名称搜索商品
     */
    @Test
    public void smokeCustomerSearchProductByName() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.get(CUSTOMER_PRODUCT).contentType("application/json;charset=UTF-8")
                        .param("name", "奥利奥缤纷双果味"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点3：管理端查询本商铺商品
     */
    @Test
    public void smokeAdminGetProductById() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_PRODUCTID, 10, 1550)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点4：管理端按名称搜索本商铺商品
     */
    @Test
    public void smokeAdminSearchProductByName() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_PRODUCT, 6).contentType("application/json;charset=UTF-8")
                        .param("name", "奥利奥缤纷双果味")
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点5：管理端新增商品
     */
    @Test
    public void smokeAdminCreateProduct() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        String body = "{\"name\":\"冒烟测试商品\",\"originalPrice\":100,\"weight\":10,\"barcode\":\"6900000000009\",\"unit\":\"个\",\"originPlace\":\"厦门\"}";
        this.mockMvc.perform(MockMvcRequestBuilders.post(ADMIN_PRODUCT, 2)
                        .content(body.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.CREATED.getErrNo())));
    }

    /**
     * 冒烟点6：管理端修改商品
     */
    @Test
    public void smokeAdminModiProduct() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        String body = "{\"name\":\"奶糖\",\"originalPrice\":200}";
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_PRODUCTID, 1, 1580)
                        .content(body.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点7：管理端删除商品
     */
    @Test
    public void smokeAdminDelProduct() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_PRODUCTID, 1, 1580)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));
    }

    /**
     * 冒烟点8：商品全生命周期（新增 -> 查询 -> 修改 -> 确认 -> 删除 -> 确认已删除）
     */
    @Test
    public void smokeProductLifeCycle() throws Exception {
        UserToken user = UserToken.builder().id(2L).name("admin2").departId(PLATFORM).build();

        // 1. 新增
        String createBody = "{\"name\":\"冒烟测试商品\",\"originalPrice\":100,\"weight\":10,\"barcode\":\"6900000000009\",\"unit\":\"个\",\"originPlace\":\"厦门\"}";
        String ret = this.mockMvc.perform(MockMvcRequestBuilders.post(ADMIN_PRODUCT, 2)
                        .content(createBody.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.CREATED.getErrNo())))
                .andReturn().getResponse().getContentAsString();

        CustomerProductVo created = JacksonUtil.parseObject(ret, "data", CustomerProductVo.class);

        // 2. 查询
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_PRODUCTID, 2, created.getId())
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        // 3. 修改
        String modiBody = "{\"name\":\"冒烟测试商品-已改\",\"originalPrice\":200}";
        this.mockMvc.perform(MockMvcRequestBuilders.put(ADMIN_PRODUCTID, 2, created.getId())
                        .content(modiBody.getBytes("utf-8"))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        // 4. 确认修改生效
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_PRODUCTID, 2, created.getId())
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.data.name", is("冒烟测试商品-已改")));

        // 5. 删除
        this.mockMvc.perform(MockMvcRequestBuilders.delete(ADMIN_PRODUCTID, 2, created.getId())
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.errno", is(ReturnNo.OK.getErrNo())));

        // 6. 确认已删除
        this.mockMvc.perform(MockMvcRequestBuilders.get(ADMIN_PRODUCTID, 2, created.getId())
                        .header("Authorization", JacksonUtil.toJson(user)))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }
}