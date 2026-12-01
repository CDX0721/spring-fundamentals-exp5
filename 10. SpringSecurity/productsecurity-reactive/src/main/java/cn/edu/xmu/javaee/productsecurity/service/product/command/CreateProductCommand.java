package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 新建商品的服务层输入。
 */
public record CreateProductCommand(
        Long shopId,
        String operator,
        String name,
        Long originalPrice,
        Long weight,
        String barcode,
        String unit,
        String originPlace
) {
}
