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
import cn.edu.xmu.javaee.productdemo.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemo.vo.ProductVo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private static final long PLATFORM_SHOP_ID = 0L;
    private static final Duration QUERY_TIMEOUT = Duration.ofSeconds(3);

    private final ProductRepository productRepository;
    private final OnSaleRepository onSaleRepository;
    private final GoodsRelationRepository goodsRelationRepository;

    public Mono<CustomerProductVo> retrieveCustomerProduct(Long id) {
        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(productNotFound(id)))
                .flatMap(this::enrichCustomerProduct)
                .timeout(QUERY_TIMEOUT)
                .doOnSubscribe(subscription -> log.debug("subscribe customer-product id={}", id))
                .doOnNext(product -> log.debug("loaded customer-product id={}", product.id()))
                .doFinally(signal -> log.debug("customer-product id={} finished with {}", id, signal));
    }

    public Flux<CustomerProductVo> retrieveCustomerProductsByName(String name) {
        return productRepository.searchByName(name)
                .concatMap(this::enrichCustomerProduct)
                .timeout(QUERY_TIMEOUT)
                .doOnSubscribe(subscription -> log.debug("subscribe customer-product search name={}", name))
                .doOnNext(product -> log.debug("stream customer-product id={}", product.id()))
                .doFinally(signal -> log.debug("customer-product search name={} finished with {}", name, signal));
    }

    public Mono<ProductVo> retrieveProduct(Long shopId, Long id) {
        return findProductInScope(shopId, id)
                .map(this::toProductVo)
                .timeout(QUERY_TIMEOUT);
    }

    public Flux<ProductVo> retrieveProductsByName(Long shopId, String name) {
        Flux<ProductEntity> products = Objects.equals(shopId, PLATFORM_SHOP_ID)
                ? productRepository.searchByName(name)
                : productRepository.searchByShopIdAndName(shopId, name);
        return products.map(this::toProductVo).timeout(QUERY_TIMEOUT);
    }

    @Transactional
    public Mono<ProductVo> createProduct(Long shopId, ProductRequest request, String operator) {
        ProductEntity product = new ProductEntity(
                null,
                shopId,
                0L,
                0L,
                request.name(),
                request.originalPrice(),
                request.weight() == null ? 1L : request.weight(),
                request.barcode(),
                request.unit(),
                request.originPlace(),
                operator,
                null,
                LocalDateTime.now(),
                null,
                0,
                null,
                null,
                0L
        );
        return productRepository.save(product).map(this::toProductVo);
    }

    @Transactional
    public Mono<Void> modifyProduct(Long shopId, Long id, ProductRequest request, String operator) {
        return findProductInScope(shopId, id)
                .flatMap(original -> {
                    ProductEntity changed = new ProductEntity(
                            original.id(),
                            original.shopId(),
                            original.categoryId(),
                            original.templateId(),
                            request.name() == null ? original.name() : request.name(),
                            request.originalPrice() == null ? original.originalPrice() : request.originalPrice(),
                            request.weight() == null ? original.weight() : request.weight(),
                            request.barcode() == null ? original.barcode() : request.barcode(),
                            request.unit() == null ? original.unit() : request.unit(),
                            request.originPlace() == null ? original.originPlace() : request.originPlace(),
                            original.creator(),
                            operator,
                            original.gmtCreate(),
                            LocalDateTime.now(),
                            original.status(),
                            original.commissionRatio(),
                            original.shopLogisticId(),
                            original.freeThreshold()
                    );
                    return productRepository.save(changed).then();
                });
    }

    @Transactional
    public Mono<Void> deleteProduct(Long shopId, Long id) {
        return findProductInScope(shopId, id)
                .flatMap(product -> onSaleRepository.deleteAllByProductId(id)
                        .then(goodsRelationRepository.deleteAllByProductId(id))
                        .then(productRepository.deleteById(id)));
    }

    private Mono<CustomerProductVo> enrichCustomerProduct(ProductEntity product) {
        Mono<Optional<OnSaleEntity>> activeSale = onSaleRepository
                .findActiveByProductId(product.id(), LocalDateTime.now())
                .next()
                .map(Optional::of)
                .defaultIfEmpty(Optional.empty());
        Mono<List<CustomerProductVo>> otherProducts = loadRelatedProducts(product.id()).collectList();
        return Mono.zip(activeSale, otherProducts)
                .map(values -> toCustomerProductVo(product, values.getT1().orElse(null), values.getT2()));
    }

    private Flux<CustomerProductVo> loadRelatedProducts(Long productId) {
        return goodsRelationRepository.findByProductIdOrderByIdAsc(productId)
                .map(GoodsRelationEntity::relateProductId)
                .filter(Objects::nonNull)
                .distinct()
                .collectList()
                .flatMapMany(ids -> ids.isEmpty()
                        ? Flux.empty()
                        : productRepository.findByIdInOrderByIdAsc(ids))
                .map(product -> toCustomerProductVo(product, null, null));
    }

    private CustomerProductVo toCustomerProductVo(ProductEntity product,
                                                    OnSaleEntity activeSale,
                                                    List<CustomerProductVo> otherProducts) {
        return new CustomerProductVo(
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
                otherProducts
        );
    }

    private ProductVo toProductVo(ProductEntity product) {
        return new ProductVo(
                product.id(),
                product.shopId(),
                null,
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
                product.gmtModified()
        );
    }

    private Mono<ProductEntity> findProductInScope(Long shopId, Long productId) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(productNotFound(productId)))
                .flatMap(product -> {
                    if (Objects.equals(shopId, PLATFORM_SHOP_ID) || Objects.equals(shopId, product.shopId())) {
                        return Mono.just(product);
                    }
                    return Mono.error(new BusinessException(
                            ReturnNo.RESOURCE_ID_OUTSCOPE,
                            "Product object (id=" + productId + ") exceeds the range of shopid = " + shopId
                    ));
                });
    }

    private BusinessException productNotFound(Long productId) {
        return new BusinessException(
                ReturnNo.RESOURCE_ID_NOTEXIST,
                "Product object (id=" + productId + ") is not exist"
        );
    }
}