package cn.edu.xmu.javaee.productsecurity.controller.product;

import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.javaee.productsecurity.controller.product.dto.ProductDto;
import cn.edu.xmu.javaee.productsecurity.controller.product.vo.ProductVo;
import cn.edu.xmu.javaee.productsecurity.service.product.ProductService;
import cn.edu.xmu.javaee.productsecurity.service.product.command.CreateProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.DeleteProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.ModifyProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.RetrieveProductCommand;
import cn.edu.xmu.javaee.productsecurity.service.product.command.SearchProductCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 管理端商品控制器。
 */
@RestController
@RequestMapping(value = "/shops/{shopId}", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    // 创建商品并直接返回创建后的商品数据。
    @PreAuthorize("hasPermission(#shopId, 'PC')")
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductVo createDraft(@P("shopId") @PathVariable Long shopId,
                                 @RequestBody @Validated(NewGroup.class) ProductDto dto) {
        log.debug("createDraft: dto = {}", dto);
        return ProductVo.from(productService.createProduct(new CreateProductCommand(
                shopId,
                dto.getName(),
                dto.getOriginalPrice(),
                dto.getWeight(),
                dto.getBarcode(),
                dto.getUnit(),
                dto.getOriginPlace())));
    }

    // 按店铺和商品 ID 返回商品数据。
    @PreAuthorize("hasPermission(#shopId, 'PR')")
    @GetMapping("/products/{id}")
    public ProductVo getProductById(@P("shopId") @PathVariable Long shopId,
                                    @PathVariable("id") Long id) {
        return ProductVo.from(productService.getProduct(
                new RetrieveProductCommand(shopId, id)));
    }

    // 按店铺和名称返回商品列表。
    @PreAuthorize("hasPermission(#shopId, 'PS')")
    @GetMapping("/products")
    public List<ProductVo> searchProductByName(@P("shopId") @PathVariable Long shopId,
                                               @RequestParam String name) {
        return productService.searchProducts(new SearchProductCommand(shopId, name))
                .stream()
                .map(ProductVo::from)
                .toList();
    }

    // 修改商品，成功时返回空响应体。
    @PreAuthorize("hasPermission(#shopId, 'PU')")
    @PutMapping("/products/{id}")
    public void modiProduct(@P("shopId") @PathVariable Long shopId,
                            @PathVariable Long id,
                            @RequestBody @Validated(UpdateGroup.class) ProductDto dto) {
        productService.modifyProduct(new ModifyProductCommand(
                shopId,
                id,
                dto.getName(),
                dto.getOriginalPrice(),
                dto.getWeight(),
                dto.getBarcode(),
                dto.getUnit(),
                dto.getOriginPlace()));
    }

    // 删除商品，成功时返回空响应体。
    @PreAuthorize("hasPermission(#shopId, 'PD')")
    @DeleteMapping("/products/{id}")
    public void delProduct(@P("shopId") @PathVariable Long shopId,
                           @PathVariable("id") Long id) {
        productService.deleteProduct(new DeleteProductCommand(shopId, id));
    }
}




