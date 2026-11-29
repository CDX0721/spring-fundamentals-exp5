package cn.edu.xmu.javaee.productsecurity.service.product.command;

/**
 * 按名称搜索商品的服务层输入。
 *
 * @param shopId 店铺 ID，平台查询时传入平台常量
 * @param name 商品名称
 */
public record SearchProductCommand(Long shopId, String name) {
}
