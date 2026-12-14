package cn.edu.xmu.javaee.productdemo.controller;

import cn.edu.xmu.javaee.productdemo.repository.GoodsRelationRepository;
import cn.edu.xmu.javaee.productdemo.repository.OnSaleRepository;
import cn.edu.xmu.javaee.productdemo.repository.ProductRepository;
import cn.edu.xmu.javaee.productdemo.repository.entity.GoodsRelationEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.OnSaleEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.ProductEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
class ProductControllersTest {

    private static final long EXISTING_PRODUCT_ID = 1550L;

    @Autowired
    private WebTestClient client;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OnSaleRepository onSaleRepository;

    @Autowired
    private GoodsRelationRepository goodsRelationRepository;

    private Locale previousLocale;
    private ProductEntity existingProduct;
    private final List<Long> temporaryProductIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        previousLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
        client = client.mutate()
                .defaultHeader(HttpHeaders.ACCEPT_LANGUAGE, "en-US")
                .build();

        existingProduct = productRepository.findById(EXISTING_PRODUCT_ID).block();
        assertNotNull(existingProduct, "测试数据库必须包含商品 1550");
    }

    @AfterEach
    void tearDown() {
        Locale.setDefault(previousLocale);
    }

    @Test
    void publicGetReadsExistingProductWithRelatedProducts() {
        client.get().uri("/products/{id}", EXISTING_PRODUCT_ID)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType(MediaType.parseMediaType("application/json;charset=UTF-8"))
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.errmsg").isEqualTo("Success")
                .jsonPath("$.data.id").isEqualTo(EXISTING_PRODUCT_ID)
                .jsonPath("$.data.name").isEqualTo(existingProduct.name())
                .jsonPath("$.data.otherProduct").isArray();
    }

    @Test
    void messagesUseAcceptLanguageHeader() {
        client.get().uri("/products/{id}", EXISTING_PRODUCT_ID)
                .header(HttpHeaders.ACCEPT_LANGUAGE, "zh-CN")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errmsg").isEqualTo("成功");
    }

    @Test
    void publicGetMapsMissingProductTo404() {
        long missingId = Long.MAX_VALUE;

        client.get().uri("/products/{id}", missingId)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(4)
                .jsonPath("$.errmsg").isEqualTo("\"Productobject (id=" + missingId + ") is not exist");
    }

    @Test
    void publicSearchReadsExistingProduct() {
        client.get().uri(uriBuilder -> uriBuilder.path("/products")
                        .queryParam("name", existingNameKeyword()).build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data[0].id").isEqualTo(EXISTING_PRODUCT_ID);
    }

    @Test
    void publicStreamReadsExistingProduct() {
        client.get().uri(uriBuilder -> uriBuilder.path("/products/stream")
                        .queryParam("name", existingNameKeyword()).build())
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .expectBody(String.class)
                .value(body -> {
                    assertTrue(body.contains("event:product"));
                    assertTrue(body.contains("\"id\":" + EXISTING_PRODUCT_ID));
                });
    }

    @Test
    void adminGetReadsExistingProduct() {
        client.get().uri("/shops/{shopId}/products/{id}", existingProduct.shopId(), EXISTING_PRODUCT_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data.shopId").isEqualTo(existingProduct.shopId())
                .jsonPath("$.data.name").isEqualTo(existingProduct.name());
    }

    @Test
    void adminSearchReadsExistingProduct() {
        client.get().uri(uriBuilder -> uriBuilder
                        .path("/shops/{shopId}/products")
                        .queryParam("name", existingNameKeyword()).build(existingProduct.shopId()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data[0].id").isEqualTo(EXISTING_PRODUCT_ID);
    }

    @Test
    void functionalSearchReadsExistingProduct() {
        client.get().uri(uriBuilder -> uriBuilder.path("/functional/products")
                        .queryParam("name", existingNameKeyword()).build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data[0].id").isEqualTo(EXISTING_PRODUCT_ID);
    }

    @Test
    void functionalAdminGetReadsExistingProduct() {
        client.get().uri("/functional/shops/{shopId}/products/{id}",
                        existingProduct.shopId(), EXISTING_PRODUCT_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.name").isEqualTo(existingProduct.name());
    }

    @Test
    void functionalAdminSearchReadsExistingProduct() {
        client.get().uri(uriBuilder -> uriBuilder
                        .path("/functional/shops/{shopId}/products")
                        .queryParam("name", existingProduct.name())
                        .build(existingProduct.shopId()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data[0].id").isEqualTo(EXISTING_PRODUCT_ID);
    }

    @Test
    void functionalCreatePersistsProduct() {
        String name = "functional-created-" + UUID.randomUUID();

        client.post().uri("/functional/shops/2/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("""
                        {"name":"%s","originalPrice":120,"weight":10,"unit":"box","originPlace":"Xiamen"}
                        """.formatted(name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.data.name").isEqualTo(name);

        ProductEntity created = productRepository.searchByName(name).blockFirst();
        assertNotNull(created);
        temporaryProductIds.add(created.id());
        assertEquals(2L, created.shopId());
        assertEquals("admin2", created.creator());
    }

    @Test
    void functionalUpdateAndDeleteTemporaryProduct() {
        ProductEntity temporary = productRepository
                .save(product(existingProduct.shopId(), "functional-update-" + UUID.randomUUID()))
                .block();
        assertNotNull(temporary);
        temporaryProductIds.add(temporary.id());

        String name = "functional-changed-" + UUID.randomUUID();
        client.put().uri("/functional/shops/{shopId}/products/{id}",
                        temporary.shopId(), temporary.id())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("{\"name\":\"" + name + "\",\"originalPrice\":300}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);

        ProductEntity changed = productRepository.findById(temporary.id()).block();
        assertNotNull(changed);
        assertEquals(name, changed.name());
        assertEquals(300L, changed.originalPrice());

        client.delete().uri("/functional/shops/{shopId}/products/{id}",
                        temporary.shopId(), temporary.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);

        StepVerifier.create(productRepository.findById(temporary.id())).verifyComplete();
    }
    private String existingNameKeyword() {
        String name = existingProduct.name();
        return name.length() <= 1 ? name : name.substring(0, name.length() - 1);
    }
    private ProductEntity product(Long shopId, String name) {
        return new ProductEntity(
                null, shopId, 0L, 0L, name, 100L, 10L, "barcode-" + name,
                "box", "Changsha", "admin", null, LocalDateTime.now(), null,
                0, null, null, 0L);
    }

    private OnSaleEntity onSale(Long productId) {
        return new OnSaleEntity(
                null, 10L, productId, 88L, LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1), 5, 0, "admin", null,
                LocalDateTime.now(), null, 50, 1);
    }

    private GoodsRelationEntity relation(Long productId, Long relatedId) {
        return new GoodsRelationEntity(null, productId, relatedId, "admin", LocalDateTime.now(), null, null);
    }
    @Test
    void adminCreatePersistsProduct() {
        String name = "created-" + UUID.randomUUID();

        client.post().uri("/shops/2/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("""
                        {"name":"%s","originalPrice":100,"weight":807,"barcode":"1234455","unit":"box","originPlace":"Changsha"}
                        """.formatted(name))
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(1)
                .jsonPath("$.data.name").isEqualTo(name)
                .jsonPath("$.data.id").isNumber();

        ProductEntity created = productRepository.searchByName(name).blockFirst();
        assertNotNull(created);
        assertEquals(name, created.name());
        assertEquals(2L, created.shopId());
        assertEquals("admin2", created.creator());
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
    void adminUpdateAndDeleteTemporaryProduct() {
        ProductEntity temporary = productRepository
                .save(product(existingProduct.shopId(), "update-" + UUID.randomUUID()))
                .block();
        assertNotNull(temporary);
        onSaleRepository.save(onSale(temporary.id())).block();
        goodsRelationRepository.save(relation(temporary.id(), EXISTING_PRODUCT_ID)).block();

        String updatedName = "updated-" + UUID.randomUUID();
        client.put().uri("/shops/{shopId}/products/{id}", temporary.shopId(), temporary.id())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "{\"id\":2,\"name\":\"admin2\",\"departId\":0}")
                .bodyValue("{\"name\":\"" + updatedName + "\",\"originalPrice\":200}")
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);

        ProductEntity updated = productRepository.findById(temporary.id()).block();
        assertNotNull(updated);
        assertEquals(updatedName, updated.name());
        assertEquals(200L, updated.originalPrice());
        assertEquals("admin2", updated.modifier());

        client.delete().uri("/shops/{shopId}/products/{id}", temporary.shopId(), temporary.id())
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.errno").isEqualTo(0);

        StepVerifier.create(productRepository.findById(temporary.id())).verifyComplete();
        StepVerifier.create(onSaleRepository.findActiveByProductId(temporary.id(), LocalDateTime.now()))
                .verifyComplete();
        StepVerifier.create(goodsRelationRepository.findByProductIdOrderByIdAsc(temporary.id()))
                .verifyComplete();
    }

    @Test
    void functionalRouteReadsExistingProduct() {
        client.get().uri("/functional/products/{id}", EXISTING_PRODUCT_ID)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.errno").isEqualTo(0)
                .jsonPath("$.data.name").isEqualTo(existingProduct.name());
    }
}
