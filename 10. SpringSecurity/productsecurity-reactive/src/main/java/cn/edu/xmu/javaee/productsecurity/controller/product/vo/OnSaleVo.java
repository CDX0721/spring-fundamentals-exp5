package cn.edu.xmu.javaee.productsecurity.controller.product.vo;

import cn.edu.xmu.javaee.productsecurity.service.product.result.OnSaleResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * 管理端在售信息响应 VO。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OnSaleVo(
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
    public static OnSaleVo from(OnSaleResult result) {
        return new OnSaleVo(result.id(), result.price(), result.beginTime(), result.endTime(),
                result.quantity(), result.maxQuantity(), result.skuSn(), result.creator(),
                result.modifier(), result.gmtCreate(), result.gmtModified());
    }
}
