package cn.edu.xmu.javaee.productsecurity.service.product.result;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端商品查询和新建服务层结果。
 */
public record ProductResult(
        Long id,
        Long shopId,
        String name,
        Long originalPrice,
        Long weight,
        String barcode,
        String unit,
        String originPlace,
        List<CustomerProductResult> otherProduct,
        List<OnSaleResult> onsaleList,
        String creator,
        String modifier,
        LocalDateTime gmtCreate,
        LocalDateTime gmtModified
) {
}
