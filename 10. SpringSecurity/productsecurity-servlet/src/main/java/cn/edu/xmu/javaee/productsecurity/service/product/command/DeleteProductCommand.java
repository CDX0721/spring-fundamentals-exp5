package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 删除商品的服务层输入。
 */
public record DeleteProductCommand(Long shopId, Long productId) {
}
