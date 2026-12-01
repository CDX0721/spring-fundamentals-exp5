package cn.edu.xmu.javaee.productsecurity.controller.product.vo;

import cn.edu.xmu.javaee.productsecurity.service.product.result.CustomerProductResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 顾客端商品接口的响应 VO。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CustomerProductVo(
        Long id,
        Long shopId,
        String skuSn,
        String name,
        Long originalPrice,
        Long weight,
        Long price,
        String barcode,
        String unit,
        String originPlace,
        Integer quantity,
        Integer maxQuantity,
        List<CustomerProductVo> otherProduct
) {
    /**
     * 将 Service Result 转换为 Controller VO。
     */
    public static CustomerProductVo from(CustomerProductResult result) {
        List<CustomerProductVo> otherProducts = result.otherProduct() == null
                ? null
                : result.otherProduct().stream().map(CustomerProductVo::from).toList();
        return new CustomerProductVo(
                result.id(),
                result.shopId(),
                result.skuSn(),
                result.name(),
                result.originalPrice(),
                result.weight(),
                result.price(),
                result.barcode(),
                result.unit(),
                result.originPlace(),
                result.quantity(),
                result.maxQuantity(),
                otherProducts);
    }
}
