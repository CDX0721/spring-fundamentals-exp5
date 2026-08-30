package cn.edu.xmu.javaee.productwebflux.controller;

import cn.edu.xmu.javaee.productwebflux.service.ProductService;
import cn.edu.xmu.javaee.productwebflux.service.vo.ProductVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    public Mono<ProductVo> getProductById(@PathVariable Long id, @PathVariable Long shopId) {
        return this.productService.getDraft(shopId, id);
    }

    @GetMapping("/products")
    public Flux<ProductVo> searchProductByName(@PathVariable Long shopId, @RequestParam String name) {
        return this.productService.retrieveProductByName(shopId, name);
    }
}
