package cn.edu.xmu.javaee.productdemo.controller;

import cn.edu.xmu.javaee.productdemo.common.ApiMessages;
import cn.edu.xmu.javaee.productdemo.common.BusinessException;
import cn.edu.xmu.javaee.productdemo.common.GlobalExceptionHandler;
import cn.edu.xmu.javaee.productdemo.common.ReturnNo;
import cn.edu.xmu.javaee.productdemo.config.OperatorResolver;
import cn.edu.xmu.javaee.productdemo.dto.ProductRequest;
import cn.edu.xmu.javaee.productdemo.router.ProductRouterConfig;
import cn.edu.xmu.javaee.productdemo.service.ProductService;
import cn.edu.xmu.javaee.productdemo.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemo.vo.ProductVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductControllersTest {

    private ProductService productService;
    private ApiMessages messages;
    private WebTestClient client;

    @BeforeEach
    void setUp() {
        productService = mock(ProductService.class);
        messages = mock(ApiMessages.class);
        when(messages.get(ReturnNo.OK)).thenReturn("Success");
        when(messages.get(ReturnNo.CREATED)).thenReturn("Created Successfully");
        when(messages.get(ReturnNo.FIELD_NOTVALID)).thenReturn("Illegal field value");

        ProductController productController = new ProductController(productService, messages);
        AdminProductController adminController = new AdminProductController(
                productService, messages, new OperatorResolver());
        this.client = WebTestClient.bindToController(productController, adminController)
                .controllerAdvice(new GlobalExceptionHandler(messages))
                .build();
    }

    @Test
    void publicGetReturnsCustomerViewWithActiveSale() {
        when(productService.retrieveCustomerProduct(1550L)).thenReturn(Mono.just(customerProduct()));

        client.get().uri("/products/1550")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.errmsg").isEqualTo("Success")
                .jsonPath("$.data.id").isEqualTo(1550)
                .jsonPath("$.data.price").isEqualTo(88)
                .jsonPath("$.data.quantity").isEqualTo(5)
                .jsonPath("$.data.otherProduct[0].id").isEqualTo(2079);
    }

    @Test
    void publicGetMapsMissingProductTo404() {
        when(productService.retrieveCustomerProduct(999999L)).thenReturn(Mono.error(new BusinessException(
                ReturnNo.RESOURCE_ID_NOTEXIST, "Product object (id=999999) is not exist")));

        client.get().uri("/products/999999")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(4)
                .jsonPath("$.errmsg").isEqualTo("Product object (id=999999) is not exist");
    }

    @Test
    void publicSearchReturnsList() {
        when(productService.retrieveCustomerProductsByName("apple")).thenReturn(Flux.just(customerProduct()));

        client.get().uri(uriBuilder -> uriBuilder.path("/products").queryParam("name", "apple").build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].name").isEqualTo("apple");
    }

    @Test
    void publicStreamReturnsServerSentEvents() {
        when(productService.retrieveCustomerProductsByName("apple")).thenReturn(Flux.just(customerProduct()));

        client.get().uri(uriBuilder -> uriBuilder.path("/products/stream")
                        .queryParam("name", "apple").build())
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .expectBody(String.class)
                .value(body -> {
                    assertTrue(body.contains("event:product"));
                    assertTrue(body.contains("\"id\":1550"));
                });
    }

    @Test
    void adminGetReturnsProduct() {
        when(productService.retrieveProduct(10L, 1550L)).thenReturn(Mono.just(adminProduct()));

        client.get().uri("/shops/10/products/1550")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data.shopId").isEqualTo(10)
                .jsonPath("$.data.name").isEqualTo("apple");
    }

    @Test
    void adminSearchReturnsList() {
        when(productService.retrieveProductsByName(10L, "apple")).thenReturn(Flux.just(adminProduct()));

        client.get().uri(uriBuilder -> uriBuilder.path("/shops/10/products")
                        .queryParam("name", "apple").build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].id").isEqualTo(1550);
    }

    @Test
    void adminCreateUsesAuthorizationNameAsOperator() {
        when(productService.createProduct(eq(2L), any(ProductRequest.class), eq("admin2")))
                .thenReturn(Mono.just(adminProduct()));

        client.post().uri("/shops/2/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("""
                        {"name":"apple","originalPrice":100,"weight":807,"barcode":"1234455","unit":"box","originPlace":"Changsha"}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(1)
                .jsonPath("$.data.name").isEqualTo("apple");
    }

    @Test
    void adminCreateRejectsMissingName() {
        client.post().uri("/shops/2/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"originalPrice\":100}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(3)
                .jsonPath("$.errmsg").isEqualTo("Product's name can not be null");
    }

    @Test
    void adminUpdateAndDeleteReturnSuccess() {
        when(productService.modifyProduct(eq(1L), eq(1580L), any(ProductRequest.class), eq("admin2")))
                .thenReturn(Mono.empty());
        when(productService.deleteProduct(1L, 1580L)).thenReturn(Mono.empty());

        client.put().uri("/shops/1/products/1580")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("{\"name\":\"apple\",\"originalPrice\":200}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);

        client.delete().uri("/shops/1/products/1580")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);
    }

    @Test
    void functionalRouteReturnsSameReactiveResponse() {
        when(productService.retrieveCustomerProduct(1550L)).thenReturn(Mono.just(customerProduct()));

        WebTestClient functionalClient = WebTestClient
                .bindToRouterFunction(new ProductRouterConfig()
                        .productFunctionalRoutes(productService, messages))
                .build();

        functionalClient.get().uri("/functional/products/1550")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data.name").isEqualTo("apple");
    }

    private CustomerProductVo customerProduct() {
        CustomerProductVo related = new CustomerProductVo(
                2079L, 10L, null, "pear", 50L, 20L, null,
                "related-barcode", "box", "Xiamen", null, null, null);
        return new CustomerProductVo(
                1550L, 10L, null, "apple", 100L, 10L, 88L,
                "barcode", "box", "Changsha", 5, 50, List.of(related));
    }

    private ProductVo adminProduct() {
        return new ProductVo(
                1550L, 10L, null, "apple", 100L, 10L, "barcode", "box", "Changsha",
                null, null, "admin2", null, LocalDateTime.of(2026, 1, 1, 0, 0), null);
    }
}