package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 修改商品的服务层输入。
 */
public record ModifyProductCommand(
        Long shopId,
        Long productId,
        String operator,
        String name,
        Long originalPrice,
        Long weight,
        String barcode,
        String unit,
        String originPlace
) {
}
