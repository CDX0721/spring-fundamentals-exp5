package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 查询单个商品的服务层输入。
 *
 * @param shopId 店铺 ID，平台查询时传入平台常量
 * @param productId 商品 ID
 */
public record RetrieveProductCommand(Long shopId, Long productId) {
}
