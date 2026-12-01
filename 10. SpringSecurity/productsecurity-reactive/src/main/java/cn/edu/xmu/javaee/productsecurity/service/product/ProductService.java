package cn.edu.xmu.javaee.productsecurity.service.product;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.productsecurity.repository.GoodsRelationRepository;
import cn.edu.xmu.javaee.productsecurity.repository.OnSaleRepository;
import cn.edu.xmu.javaee.productsecurity.repository.ProductRepository;
import cn.edu.xmu.javaee.productsecurity.repository.entity.GoodsRelationEntity;
import cn.edu.xmu.javaee.productsecurity.repository.entity.OnSaleEntity;
import cn.edu.xmu.javaee.productsecurity.repository.entity.ProductEntity;
import cn.edu.xmu.javaee.productsecurity.service.product.command.CreateProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.DeleteProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.ModifyProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.RetrieveProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.SearchProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.result.CustomerProductResult;
import cn.edu.xmu.javaee.productsecurity.service.product.result.DeleteProductResult;
import cn.edu.xmu.javaee.productsecurity.service.product.result.ModifyProductResult;
import cn.edu.xmu.javaee.productsecurity.service.product.result.OnSaleResult;
import cn.edu.xmu.javaee.productsecurity.service.product.result.ProductResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 响应式商品业务服务。
 *
 * <p>输入统一为 Command，输出统一为 Result，Controller DTO/VO 不进入 Service。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private static final long PLATFORM_SHOP_ID = 0L;
    private static final Duration QUERY_TIMEOUT = Duration.ofSeconds(5);

    private final ProductRepository productRepository;
    private final OnSaleRepository onSaleRepository;
    private final GoodsRelationRepository goodsRelationRepository;

    /**
     * 获取顾客端商品详情。
     */
    @Transactional(readOnly = true)
    public Mono<CustomerProductResult> getCustomerProduct(RetrieveProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return productRepository.findById(command.productId())
                .switchIfEmpty(Mono.error(productNotFound(command.productId())))
                .flatMap(this::enrichCustomerProduct)
                .timeout(QUERY_TIMEOUT)
                .doOnSubscribe(subscription -> log.debug(
                        "subscribe customer-product id={}", command.productId()))
                .doOnNext(product -> log.debug("loaded customer-product id={}", product.id()))
                .doFinally(signal -> log.debug(
                        "customer-product id={} finished with {}", command.productId(), signal));
    }

    /**
     * 搜索顾客端商品。
     */
    @Transactional(readOnly = true)
    public Flux<CustomerProductResult> searchCustomerProducts(SearchProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return searchProductEntities(command.shopId(), command.name())
                .concatMap(this::enrichCustomerProduct)
                .timeout(QUERY_TIMEOUT)
                .doOnSubscribe(subscription -> log.debug(
                        "subscribe customer-product search name={}", command.name()))
                .doFinally(signal -> log.debug(
                        "customer-product search name={} finished with {}", command.name(), signal));
    }

    /**
     * 获取管理端商品详情。
     */
    @Transactional(readOnly = true)
    public Mono<ProductResult> getProduct(RetrieveProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return findProductInScope(command.shopId(), command.productId())
                .map(this::toProductResult)
                .timeout(QUERY_TIMEOUT);
    }

    /**
     * 搜索管理端商品。
     */
    @Transactional(readOnly = true)
    public Flux<ProductResult> searchProducts(SearchProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return searchProductEntities(command.shopId(), command.name())
                .map(this::toProductResult)
                .timeout(QUERY_TIMEOUT);
    }

    /**
     * 新建商品。
     */
    @Transactional
    public Mono<ProductResult> createProduct(CreateProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        String operator = Objects.requireNonNullElse(command.operator(), "system");
        ProductEntity draft = ProductEntity.draft(command.shopId(), operator);
        ProductEntity product = new ProductEntity(
                null,
                command.shopId(),
                draft.categoryId(),
                draft.templateId(),
                command.name(),
                command.originalPrice(),
                command.weight() == null ? draft.weight() : command.weight(),
                command.barcode(),
                command.unit(),
                command.originPlace(),
                operator,
                null,
                LocalDateTime.now(),
                null,
                draft.status(),
                draft.commissionRatio(),
                draft.shopLogisticId(),
                draft.freeThreshold());
        return productRepository.save(product)
                .map(this::toProductResult)
                .doOnNext(created -> log.debug("created product id={} shopId={}",
                        created.id(), created.shopId()));
    }

    /**
     * 修改商品，只覆盖 Command 中的非空字段。
     */
    @Transactional
    public Mono<ModifyProductResult> modifyProduct(ModifyProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return findProductInScope(command.shopId(), command.productId())
                .flatMap(original -> {
                    ProductEntity changed = new ProductEntity(
                            original.id(),
                            original.shopId(),
                            original.categoryId(),
                            original.templateId(),
                            valueOr(command.name(), original.name()),
                            valueOr(command.originalPrice(), original.originalPrice()),
                            valueOr(command.weight(), original.weight()),
                            valueOr(command.barcode(), original.barcode()),
                            valueOr(command.unit(), original.unit()),
                            valueOr(command.originPlace(), original.originPlace()),
                            original.creator(),
                            Objects.requireNonNullElse(command.operator(), "system"),
                            original.gmtCreate(),
                            LocalDateTime.now(),
                            original.status(),
                            original.commissionRatio(),
                            original.shopLogisticId(),
                            original.freeThreshold());
                    return productRepository.save(changed);
                })
                .thenReturn(new ModifyProductResult(command.productId()));
    }

    /**
     * 删除商品及其在售、关联数据。
     */
    @Transactional
    public Mono<DeleteProductResult> deleteProduct(DeleteProductCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return findProductInScope(command.shopId(), command.productId())
                .flatMap(ignored -> onSaleRepository.deleteAllByProductId(command.productId())
                        .then(goodsRelationRepository.deleteAllByProductId(command.productId()))
                        .then(productRepository.deleteById(command.productId())))
                .thenReturn(new DeleteProductResult(command.productId()));
    }

    private Flux<ProductEntity> searchProductEntities(Long shopId, String name) {
        return Objects.equals(shopId, PLATFORM_SHOP_ID)
                ? productRepository.searchByName(name)
                : productRepository.searchByShopIdAndName(shopId, name);
    }

    private Mono<CustomerProductResult> enrichCustomerProduct(ProductEntity product) {
        Mono<Optional<OnSaleEntity>> activeSale = onSaleRepository
                .findActiveByProductId(product.id(), LocalDateTime.now())
                .next()
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty());
        Mono<List<CustomerProductResult>> otherProducts =
                loadRelatedProducts(product.id()).collectList();
        return Mono.zip(activeSale, otherProducts)
                .map(values -> toCustomerProductResult(
                        product,
                        values.getT1().orElse(null),
                        values.getT2()));
    }

    private Flux<CustomerProductResult> loadRelatedProducts(Long productId) {
        return goodsRelationRepository.findByProductIdOrderByIdAsc(productId)
                .map(GoodsRelationEntity::relateProductId)
                .filter(Objects::nonNull)
                .distinct()
                .collectList()
                .flatMapMany(ids -> ids.isEmpty()
                        ? Flux.empty()
                        : productRepository.findByIdInOrderByIdAsc(ids))
                .map(product -> toCustomerProductResult(product, null, List.of()));
    }

    private CustomerProductResult toCustomerProductResult(
            ProductEntity product,
            OnSaleEntity activeSale,
            List<CustomerProductResult> otherProducts) {
        return new CustomerProductResult(
                product.id(),
                product.shopId(),
                null,
                product.name(),
                product.originalPrice(),
                product.weight(),
                activeSale == null ? null : activeSale.price(),
                product.barcode(),
                product.unit(),
                product.originPlace(),
                activeSale == null ? null : activeSale.quantity(),
                activeSale == null ? null : activeSale.maxQuantity(),
                otherProducts);
    }

    private ProductResult toProductResult(ProductEntity product) {
        return new ProductResult(
                product.id(),
                product.shopId(),
                product.name(),
                product.originalPrice(),
                product.weight(),
                product.barcode(),
                product.unit(),
                product.originPlace(),
                null,
                null,
                product.creator(),
                product.modifier(),
                product.gmtCreate(),
                product.gmtModified());
    }

    private OnSaleResult toOnSaleResult(OnSaleEntity sale) {
        return new OnSaleResult(
                sale.id(),
                sale.price(),
                sale.beginTime(),
                sale.endTime(),
                sale.quantity(),
                sale.maxQuantity(),
                null,
                sale.creator(),
                sale.modifier(),
                sale.gmtCreate(),
                sale.gmtModified());
    }

    private Mono<ProductEntity> findProductInScope(Long shopId, Long productId) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(productNotFound(productId)))
                .flatMap(product -> {
                    if (Objects.equals(shopId, PLATFORM_SHOP_ID)
                            || Objects.equals(shopId, product.shopId())) {
                        return Mono.just(product);
                    }
                    return Mono.error(new BusinessException(
                            ReturnNo.RESOURCE_ID_OUTSCOPE,
                            "Product object (id=" + productId
                                    + ") exceeds the range of shopid = " + shopId));
                });
    }

    private BusinessException productNotFound(Long productId) {
        return new BusinessException(
                ReturnNo.RESOURCE_ID_NOTEXIST,
                "Product object (id=" + productId + ") is not exist");
    }

    private <T> T valueOr(T value, T fallback) {
        return value == null ? fallback : value;
    }
}

