package cn.edu.xmu.javaee.productsecurity.controller.product;

import cn.edu.xmu.javaee.productsecurity.controller.product.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productsecurity.service.product.ProductService;
import cn.edu.xmu.javaee.productsecurity.service.product.command.RetrieveProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.SearchProductCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;

/**
 * 商品公开查询控制器。
 */
@RestController
@RequestMapping(value = "/products", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // 按商品 ID 返回顾客端商品详情。
    @GetMapping("{id}")
    public CustomerProductVo getProductById(@PathVariable("id") Long id) {
        log.debug("getProductById: id = {}", id);
        return CustomerProductVo.from(productService.getCustomerProduct(
                new RetrieveProductCommand(PLATFORM, id)));
    }

    // 按商品名称返回顾客端商品列表。
    @GetMapping("")
    public List<CustomerProductVo> searchProductByName(@RequestParam String name) {
        return productService.searchCustomerProducts(
                        new SearchProductCommand(PLATFORM, name))
                .stream()
                .map(CustomerProductVo::from)
                .toList();
    }
}
