package cn.edu.xmu.javaee.productsecurity.controller.product.vo;

import cn.edu.xmu.javaee.productsecurity.service.product.result.ProductResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端商品接口的响应 VO。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductVo(
        Long id,
        Long shopId,
        String name,
        Long originalPrice,
        Long weight,
        String barcode,
        String unit,
        String originPlace,
        List<CustomerProductVo> otherProduct,
        List<OnSaleVo> onsaleList,
        String creator,
        String modifier,
        LocalDateTime gmtCreate,
        LocalDateTime gmtModified
) {
    /**
     * 将 Service Result 转换为 Controller VO。
     */
    public static ProductVo from(ProductResult result) {
        List<CustomerProductVo> otherProducts = result.otherProduct() == null
                ? null
                : result.otherProduct().stream().map(CustomerProductVo::from).toList();
        List<OnSaleVo> onSales = result.onsaleList() == null
                ? null
                : result.onsaleList().stream().map(OnSaleVo::from).toList();
        return new ProductVo(
                result.id(),
                result.shopId(),
                result.name(),
                result.originalPrice(),
                result.weight(),
                result.barcode(),
                result.unit(),
                result.originPlace(),
                otherProducts,
                onSales,
                result.creator(),
                result.modifier(),
                result.gmtCreate(),
                result.gmtModified());
    }
}
