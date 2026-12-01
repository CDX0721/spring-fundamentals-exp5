package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 按名称搜索商品的服务层输入。
 */
public record SearchProductCommand(Long shopId, String name) {
}
