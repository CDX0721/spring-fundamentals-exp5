package cn.edu.xmu.javaee.productsecurity.controller.product.vo;

import cn.edu.xmu.javaee.productsecurity.service.product.result.OnSaleResult;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

/**
 * 对外输出的商品在售信息。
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
    /**
     * 将 Service Result 转换为 Controller VO。
     */
    public static OnSaleVo from(OnSaleResult result) {
        return new OnSaleVo(
                result.id(),
                result.price(),
                result.beginTime(),
                result.endTime(),
                result.quantity(),
                result.maxQuantity(),
                result.skuSn(),
                result.creator(),
                result.modifier(),
                result.gmtCreate(),
                result.gmtModified());
    }
}
