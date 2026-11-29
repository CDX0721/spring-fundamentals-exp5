package cn.edu.xmu.javaee.productsecurity.service.product.result;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 顾客端商品查询结果。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CustomerProductResult(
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
        List<CustomerProductResult> otherProduct
) {
}
