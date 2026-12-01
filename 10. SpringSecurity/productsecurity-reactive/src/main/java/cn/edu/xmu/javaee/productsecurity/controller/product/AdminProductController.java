package cn.edu.xmu.javaee.productsecurity.controller.product;

import cn.edu.xmu.javaee.core.model.UserToken;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 管理端商品控制器。
 */
@RestController
@RequestMapping(value = "/shops/{shopId}/products", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @PreAuthorize("hasPermission(#shopId, 'PC')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductVo> createDraft(
            @P("shopId") @PathVariable Long shopId,
            @Validated(NewGroup.class) @RequestBody ProductDto dto,
            @AuthenticationPrincipal UserToken user) {
        return productService.createProduct(new CreateProductCommand(
                        shopId,
                        operator(user),
                        dto.name(),
                        dto.originalPrice(),
                        dto.weight(),
                        dto.barcode(),
                        dto.unit(),
                        dto.originPlace()))
                .map(ProductVo::from);
    }

    @PreAuthorize("hasPermission(#shopId, 'PR')")
    @GetMapping("/{id}")
    public Mono<ProductVo> getProductById(
            @P("shopId") @PathVariable Long shopId,
            @PathVariable Long id) {
        return productService.getProduct(new RetrieveProductCommand(shopId, id))
                .map(ProductVo::from);
    }

    @PreAuthorize("hasPermission(#shopId, 'PS')")
    @GetMapping
    public Flux<ProductVo> searchProductByName(
            @P("shopId") @PathVariable Long shopId,
            @RequestParam String name) {
        return productService.searchProducts(new SearchProductCommand(shopId, name))
                .map(ProductVo::from);
    }

    @PreAuthorize("hasPermission(#shopId, 'PU')")
    @PutMapping("/{id}")
    public Mono<Void> modifyProduct(
            @P("shopId") @PathVariable Long shopId,
            @PathVariable Long id,
            @Validated(UpdateGroup.class) @RequestBody ProductDto dto,
            @AuthenticationPrincipal UserToken user) {
        return productService.modifyProduct(new ModifyProductCommand(
                        shopId,
                        id,
                        operator(user),
                        dto.name(),
                        dto.originalPrice(),
                        dto.weight(),
                        dto.barcode(),
                        dto.unit(),
                        dto.originPlace()))
                .then();
    }

    @PreAuthorize("hasPermission(#shopId, 'PD')")
    @DeleteMapping("/{id}")
    public Mono<Void> deleteProduct(
            @P("shopId") @PathVariable Long shopId,
            @PathVariable Long id) {
        return productService.deleteProduct(new DeleteProductCommand(shopId, id)).then();
    }

    private String operator(UserToken user) {
        return user == null || user.getName() == null ? "system" : user.getName();
    }
}
