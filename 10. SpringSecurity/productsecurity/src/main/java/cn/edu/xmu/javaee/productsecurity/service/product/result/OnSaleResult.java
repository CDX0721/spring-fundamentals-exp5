package cn.edu.xmu.javaee.productsecurity.service.product.result;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * 商品在售信息。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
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
