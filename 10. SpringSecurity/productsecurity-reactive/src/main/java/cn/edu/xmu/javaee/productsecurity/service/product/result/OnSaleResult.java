package cn.edu.xmu.javaee.productsecurity.service.product.result;

import java.time.LocalDateTime;

/**
 * 商品在售信息服务层结果。
 */
public record OnSaleResult(
        Long id,
        Long price,
        LocalDateTime beginTime,
        LocalDateTime endTime,
        Integer quantity,
        Integer maxQuantity,
        String skuSn,
        String creator,
        String modifier,
        LocalDateTime gmtCreate,
        LocalDateTime gmtModified
) {
}
