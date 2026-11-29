package cn.edu.xmu.javaee.productsecurity.service.product.result;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端商品查询和新建结果。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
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
