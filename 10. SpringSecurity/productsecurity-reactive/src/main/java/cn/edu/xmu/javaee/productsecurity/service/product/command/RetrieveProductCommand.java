package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 查询单个商品的服务层输入。
 */
public record RetrieveProductCommand(Long shopId, Long productId) {
}
