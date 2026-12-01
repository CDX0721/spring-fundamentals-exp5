package cn.edu.xmu.javaee.productsecurity.service.product.result;

import java.util.List;

/**
 * 顾客端商品查询服务层结果。
 */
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
