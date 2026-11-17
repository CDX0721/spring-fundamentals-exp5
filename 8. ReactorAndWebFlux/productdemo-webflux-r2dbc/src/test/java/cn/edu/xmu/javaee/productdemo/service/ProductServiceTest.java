package cn.edu.xmu.javaee.productdemo.service;

import cn.edu.xmu.javaee.productdemo.common.BusinessException;
import cn.edu.xmu.javaee.productdemo.common.ReturnNo;
import cn.edu.xmu.javaee.productdemo.repository.GoodsRelationRepository;
import cn.edu.xmu.javaee.productdemo.repository.OnSaleRepository;
import cn.edu.xmu.javaee.productdemo.repository.ProductRepository;
import cn.edu.xmu.javaee.productdemo.repository.entity.GoodsRelationEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.OnSaleEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.ProductEntity;
import cn.edu.xmu.javaee.productdemo.service.domain.ProductCommand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class ProductServiceTest {

    private static final long EXISTING_PRODUCT_ID = 1550L;

    @Autowired
    private ProductService service;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OnSaleRepository onSaleRepository;

    @Autowired
    private GoodsRelationRepository goodsRelationRepository;

    private ProductEntity existingProduct;
    private final List<Long> temporaryProductIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        existingProduct = productRepository.findById(EXISTING_PRODUCT_ID).block();
        assertNotNull(existingProduct, "测试数据库必须包含商品 1550");
    }

    @AfterEach
    void tearDown() {
        for (Long productId : temporaryProductIds) {
            onSaleRepository.deleteAllByProductId(productId)
                    .then(goodsRelationRepository.deleteAllByProductId(productId))
                    .then(productRepository.deleteById(productId))
                    .onErrorResume(error -> reactor.core.publisher.Mono.empty())
                    .block();
        }
        temporaryProductIds.clear();
    }
    @Test
    void publicProductReadsExistingDataAndRelatedProducts() {
        StepVerifier.create(service.retrieveCustomerProduct(EXISTING_PRODUCT_ID))
                .assertNext(vo -> {
                    assertEquals(EXISTING_PRODUCT_ID, vo.id());
                    assertEquals(existingProduct.name(), vo.name());
                    assertNotNull(vo.otherProduct());
                })
                .verifyComplete();
    }

    @Test
    void missingPublicProductIs404() {
        StepVerifier.create(service.retrieveCustomerProduct(Long.MAX_VALUE))
                .expectErrorSatisfies(error -> {
                    assertTrue(error instanceof BusinessException);
                    assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, ((BusinessException) error).getReturnNo());
                })
                .verify();
    }

    @Test
    void adminReadRejectsProductFromAnotherShop() {
        long otherShopId = existingProduct.shopId() == null ? 1L : existingProduct.shopId() + 1L;

        StepVerifier.create(service.retrieveProduct(otherShopId, EXISTING_PRODUCT_ID))
                .expectErrorSatisfies(error -> {
                    assertTrue(error instanceof BusinessException);
                    assertEquals(ReturnNo.RESOURCE_ID_OUTSCOPE, ((BusinessException) error).getReturnNo());
                })
                .verify();
    }

    @Test
    void adminReadMapsExistingProductToVo() {
        StepVerifier.create(service.retrieveProduct(existingProduct.shopId(), EXISTING_PRODUCT_ID))
                .assertNext(vo -> {
                    assertEquals(EXISTING_PRODUCT_ID, vo.id());
                    assertEquals(existingProduct.name(), vo.name());
                })
                .verifyComplete();
    }

    @Test
    void createPersistsShopAndOperator() {
        String name = "created-" + UUID.randomUUID();
        ProductCommand command = new ProductCommand(name, 100L, 807L, "1234455", "box", "Changsha");

        StepVerifier.create(service.createProduct(2L, command, "admin2"))
                .assertNext(vo -> {
                    assertNotNull(vo.id());
                    assertEquals(name, vo.name());
                })
                .verifyComplete();

        ProductEntity created = productRepository.searchByName(name).blockFirst();
        assertNotNull(created);
        assertEquals(2L, created.shopId());
        assertEquals("admin2", created.creator());
        assertEquals(807L, created.weight());
    }

    @Test
    void modifyCopiesNonNullFieldsAndUpdatesAuditFields() {
        String name = "update-" + UUID.randomUUID();
        ProductEntity temporary = productRepository.save(product(existingProduct.shopId(), name)).block();
        temporaryProductIds.add(temporary.id());
        ProductCommand command = new ProductCommand(name + "-changed", null, null, null, null, null);

        StepVerifier.create(service.modifyProduct(existingProduct.shopId(), temporary.id(), command, "editor"))
                .verifyComplete();

        ProductEntity changed = productRepository.findById(temporary.id()).block();
        assertNotNull(changed);
        assertEquals(name + "-changed", changed.name());
        assertEquals(temporary.originalPrice(), changed.originalPrice());
        assertEquals("editor", changed.modifier());
    }

    @Test
    void deleteRemovesDependentRowsBeforeProduct() {
        ProductEntity temporary = productRepository.save(product(existingProduct.shopId(), "delete-" + UUID.randomUUID())).block();
        temporaryProductIds.add(temporary.id());
        OnSaleEntity sale = onSaleRepository.save(onSale(temporary.id())).block();
        GoodsRelationEntity relation = goodsRelationRepository.save(relation(temporary.id(), EXISTING_PRODUCT_ID)).block();

        StepVerifier.create(service.deleteProduct(existingProduct.shopId(), temporary.id())).verifyComplete();

        StepVerifier.create(productRepository.findById(temporary.id())).verifyComplete();
        StepVerifier.create(onSaleRepository.findById(sale.id())).verifyComplete();
        StepVerifier.create(goodsRelationRepository.findById(relation.id())).verifyComplete();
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
}
