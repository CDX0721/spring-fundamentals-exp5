package cn.edu.xmu.javaee.productsecurity.service.product;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.productsecurity.dao.ProductDao;
import cn.edu.xmu.javaee.productsecurity.dao.bo.OnSale;
import cn.edu.xmu.javaee.productsecurity.dao.bo.Product;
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

import java.util.List;
import java.util.Objects;

/**
 * 商品业务服务。
 *
 * <p>所有公开方法只接收 Command 并返回 Result，Controller DTO 和 DAO BO
 * 都不会跨越 Service 边界。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductDao productDao;

    /**
     * 获取顾客端商品详情。
     */
    public CustomerProductResult getCustomerProduct(RetrieveProductCommand command)
            throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        log.debug("getCustomerProduct: shopId={}, productId={}",
                command.shopId(), command.productId());
        Product product = productDao.findById(command.shopId(), command.productId());
        return toCustomerProductResult(product);
    }

    /**
     * 按名称搜索顾客端商品。
     */
    public List<CustomerProductResult> searchCustomerProducts(SearchProductCommand command)
            throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        log.debug("searchCustomerProducts: shopId={}, name={}",
                command.shopId(), command.name());
        return productDao.retrieveByName(command.shopId(), command.name())
                .stream()
                .map(this::toCustomerProductResult)
                .toList();
    }

    /**
     * 获取管理端商品详情。
     */
    public ProductResult getProduct(RetrieveProductCommand command) throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        log.debug("getProduct: shopId={}, productId={}",
                command.shopId(), command.productId());
        return toProductResult(productDao.findSimpleProductById(
                command.shopId(), command.productId()));
    }

    /**
     * 按名称搜索管理端商品。
     */
    public List<ProductResult> searchProducts(SearchProductCommand command)
            throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        log.debug("searchProducts: shopId={}, name={}", command.shopId(), command.name());
        return productDao.retrieveByName(command.shopId(), command.name())
                .stream()
                .map(this::toProductResult)
                .toList();
    }

    /**
     * 新建商品并返回保存后的结果。
     */
    public ProductResult createProduct(CreateProductCommand command) throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        Product product = Product.builder()
                .shopId(command.shopId())
                .name(command.name())
                .originalPrice(command.originalPrice())
                .weight(command.weight())
                .barcode(command.barcode())
                .unit(command.unit())
                .originPlace(command.originPlace())
                .build();
        Product saved = productDao.insert(product);
        Product loaded = productDao.findById(saved.getShopId(), saved.getId());
        return toProductResult(loaded);
    }

    /**
     * 修改商品并返回被修改的商品 ID。
     */
    public ModifyProductResult modifyProduct(ModifyProductCommand command)
            throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        Product product = Product.builder()
                .id(command.productId())
                .shopId(command.shopId())
                .name(command.name())
                .originalPrice(command.originalPrice())
                .weight(command.weight())
                .barcode(command.barcode())
                .unit(command.unit())
                .originPlace(command.originPlace())
                .build();
        productDao.update(product);
        return new ModifyProductResult(command.productId());
    }

    /**
     * 删除商品并返回被删除的商品 ID。
     */
    public DeleteProductResult deleteProduct(DeleteProductCommand command)
            throws BusinessException {
        Objects.requireNonNull(command, "command must not be null");
        productDao.delete(command.productId());
        return new DeleteProductResult(command.productId());
    }

    // 将 DAO 商品对象转换为顾客端结果。
    private CustomerProductResult toCustomerProductResult(Product product) {
        OnSale onSale = firstOnSale(product.getOnSaleList());
        List<CustomerProductResult> otherProducts = product.getOtherProduct() == null
                ? List.of()
                : product.getOtherProduct().stream()
                        .map(this::toCustomerProductResult)
                        .toList();
        return new CustomerProductResult(
                product.getId(),
                product.getShopId(),
                onSale == null ? null : onSale.getSkuSn(),
                product.getName(),
                product.getOriginalPrice(),
                product.getWeight(),
                onSale == null ? null : onSale.getPrice(),
                product.getBarcode(),
                product.getUnit(),
                product.getOriginPlace(),
                onSale == null ? null : onSale.getQuantity(),
                onSale == null ? null : onSale.getMaxQuantity(),
                otherProducts);
    }

    // 将 DAO 商品对象转换为管理端结果。
    private ProductResult toProductResult(Product product) {
        List<CustomerProductResult> otherProducts = product.getOtherProduct() == null
                ? null
                : product.getOtherProduct().stream()
                        .map(this::toCustomerProductResult)
                        .toList();
        List<OnSaleResult> onSales = product.getOnSaleList() == null
                ? null
                : product.getOnSaleList().stream().map(this::toOnSaleResult).toList();
        return new ProductResult(
                product.getId(),
                product.getShopId(),
                product.getName(),
                product.getOriginalPrice(),
                product.getWeight(),
                product.getBarcode(),
                product.getUnit(),
                product.getOriginPlace(),
                otherProducts,
                onSales,
                product.getCreatorName(),
                product.getModifierName(),
                product.getGmtCreate(),
                product.getGmtModified());
    }

    // 转换在售信息。
    private OnSaleResult toOnSaleResult(OnSale onSale) {
        return new OnSaleResult(
                onSale.getId(),
                onSale.getPrice(),
                onSale.getBeginTime(),
                onSale.getEndTime(),
                onSale.getQuantity(),
                onSale.getMaxQuantity(),
                onSale.getSkuSn(),
                onSale.getCreatorName(),
                onSale.getModifierName(),
                onSale.getGmtCreate(),
                onSale.getGmtModified());
    }

    // 取当前有效的第一条在售记录。
    private OnSale firstOnSale(List<OnSale> onSales) {
        return onSales == null || onSales.isEmpty() ? null : onSales.getFirst();
    }
}
