package cn.edu.xmu.javaee.productdemo.service;

import cn.edu.xmu.javaee.productdemo.common.BusinessException;
import cn.edu.xmu.javaee.productdemo.common.ReturnNo;
import cn.edu.xmu.javaee.productdemo.dto.ProductRequest;
import cn.edu.xmu.javaee.productdemo.repository.GoodsRelationRepository;
import cn.edu.xmu.javaee.productdemo.repository.OnSaleRepository;
import cn.edu.xmu.javaee.productdemo.repository.ProductRepository;
import cn.edu.xmu.javaee.productdemo.repository.entity.GoodsRelationEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.OnSaleEntity;
import cn.edu.xmu.javaee.productdemo.repository.entity.ProductEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    private ProductRepository productRepository;
    private OnSaleRepository onSaleRepository;
    private GoodsRelationRepository goodsRelationRepository;
    private ProductService service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        onSaleRepository = mock(OnSaleRepository.class);
        goodsRelationRepository = mock(GoodsRelationRepository.class);
        service = new ProductService(productRepository, onSaleRepository, goodsRelationRepository);
    }

    @Test
    void publicProductCombinesSaleAndRelatedProducts() {
        when(productRepository.findById(1550L)).thenReturn(Mono.just(product(1550L, 10L, "apple")));
        when(onSaleRepository.findActiveByProductId(eq(1550L), any(LocalDateTime.class)))
                .thenReturn(Flux.just(onSale(1550L, 88L, 5, 50)));
        when(goodsRelationRepository.findByProductIdOrderByIdAsc(1550L))
                .thenReturn(Flux.just(relation(1550L, 2079L)));
        when(productRepository.findByIdInOrderByIdAsc(anyCollection()))
                .thenReturn(Flux.just(product(2079L, 10L, "pear")));

        StepVerifier.create(service.retrieveCustomerProduct(1550L))
                .assertNext(product -> {
                    assertEquals(1550L, product.id());
                    assertEquals(88L, product.price());
                    assertEquals(5, product.quantity());
                    assertEquals(1, product.otherProduct().size());
                    assertEquals(2079L, product.otherProduct().get(0).id());
                })
                .verifyComplete();
    }

    @Test
    void missingPublicProductIs404() {
        when(productRepository.findById(999999L)).thenReturn(Mono.empty());

        StepVerifier.create(service.retrieveCustomerProduct(999999L))
                .expectErrorSatisfies(error -> {
                    assertTrue(error instanceof BusinessException);
                    assertEquals(ReturnNo.RESOURCE_ID_NOTEXIST, ((BusinessException) error).getReturnNo());
                })
                .verify();
    }

    @Test
    void adminReadRejectsProductFromAnotherShop() {
        when(productRepository.findById(1550L)).thenReturn(Mono.just(product(1550L, 10L, "apple")));

        StepVerifier.create(service.retrieveProduct(9L, 1550L))
                .expectErrorSatisfies(error -> {
                    assertTrue(error instanceof BusinessException);
                    assertEquals(ReturnNo.RESOURCE_ID_OUTSCOPE, ((BusinessException) error).getReturnNo());
                })
                .verify();
    }

    @Test
    void createPersistsShopAndOperator() {
        when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> {
            ProductEntity entity = invocation.getArgument(0);
            return Mono.just(new ProductEntity(
                    99L, entity.shopId(), entity.categoryId(), entity.templateId(), entity.name(),
                    entity.originalPrice(), entity.weight(), entity.barcode(), entity.unit(),
                    entity.originPlace(), entity.creator(), entity.modifier(), entity.gmtCreate(),
                    entity.gmtModified(), entity.status(), entity.commissionRatio(),
                    entity.shopLogisticId(), entity.freeThreshold()));
        });

        ProductRequest request = new ProductRequest("apple", 100L, 807L, "1234455", "box", "Changsha");
        StepVerifier.create(service.createProduct(2L, request, "admin2"))
                .assertNext(product -> assertEquals(99L, product.id()))
                .verifyComplete();

        ArgumentCaptor<ProductEntity> captor = ArgumentCaptor.forClass(ProductEntity.class);
        verify(productRepository).save(captor.capture());
        ProductEntity saved = captor.getValue();
        assertEquals(2L, saved.shopId());
        assertEquals("admin2", saved.creator());
        assertNotNull(saved.gmtCreate());
    }

    @Test
    void deleteRemovesDependentRowsBeforeProduct() {
        when(productRepository.findById(1550L)).thenReturn(Mono.just(product(1550L, 10L, "apple")));
        when(onSaleRepository.deleteAllByProductId(1550L)).thenReturn(Mono.empty());
        when(goodsRelationRepository.deleteAllByProductId(1550L)).thenReturn(Mono.empty());
        when(productRepository.deleteById(1550L)).thenReturn(Mono.empty());

        StepVerifier.create(service.deleteProduct(0L, 1550L)).verifyComplete();

        verify(onSaleRepository).deleteAllByProductId(1550L);
        verify(goodsRelationRepository).deleteAllByProductId(1550L);
        verify(productRepository).deleteById(1550L);
    }

    @Test
    void hangingQueryIsTerminatedByReactiveTimeout() {
        when(productRepository.findById(404L)).thenReturn(Mono.never());

        StepVerifier.withVirtualTime(() -> service.retrieveCustomerProduct(404L))
                .thenAwait(Duration.ofSeconds(4))
                .expectError(TimeoutException.class)
                .verify();
    }

    private ProductEntity product(Long id, Long shopId, String name) {
        return new ProductEntity(
                id, shopId, 0L, 0L, name, 100L, 10L, "barcode", "box", "Changsha",
                "admin", null, LocalDateTime.now(), null, 0, null, null, 0L);
    }

    private OnSaleEntity onSale(Long productId, Long price, Integer quantity, Integer maxQuantity) {
        return new OnSaleEntity(
                1L, 10L, productId, price, LocalDateTime.now().minusDays(1),
                LocalDateTime.now().plusDays(1), quantity, 0, "admin", null,
                LocalDateTime.now(), null, maxQuantity, 1);
    }

    private GoodsRelationEntity relation(Long productId, Long relatedId) {
        return new GoodsRelationEntity(1L, productId, relatedId, null, null, null, null);
    }
}