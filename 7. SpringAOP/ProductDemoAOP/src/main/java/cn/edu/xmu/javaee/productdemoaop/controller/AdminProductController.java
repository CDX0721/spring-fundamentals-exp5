package cn.edu.xmu.javaee.productdemoaop.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.javaee.productdemoaop.controller.dto.ProductDto;
import cn.edu.xmu.javaee.productdemoaop.controller.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemoaop.controller.vo.ProductVo;
import cn.edu.xmu.javaee.productdemoaop.dao.bo.Product;
import cn.edu.xmu.javaee.productdemoaop.service.ProductService;
import cn.edu.xmu.javaee.core.util.RequestVariables;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.OKRETURN;
import static cn.edu.xmu.javaee.core.util.Common.changeHttpStatus;


/**
 * 商品控制器
 * @author Ming Qiu
 */
@RestController /*Restful的Controller对象*/
@RequestMapping(value = "/shops/{shopId}", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final RequestVariables requestVariables;
    private final MessageSource messageSource;

    @PostMapping("/products")
    public ReturnObject createDraft(@PathVariable Long shopId,
                                    @RequestBody @Validated(value = NewGroup.class) ProductDto dto) {

        Locale locale = requestVariables.getLocale();
        log.debug("createDraft: dto = {}, locale = {}",dto, locale);
        Product product = CloneFactory.copy(new Product(), dto);
        product.setShopId(shopId);
        Product retProduct = productService.createProduct(product);
        CustomerProductVo vo = CloneFactory.copy(new CustomerProductVo(), retProduct);
        return new ReturnObject(ReturnNo.CREATED, this.messageSource.getMessage(ReturnNo.CREATED.getMessage(), null, locale), vo);
    }

    @GetMapping("/products/{id}")
    public ReturnObject getProductById(@PathVariable Long shopId, @PathVariable("id") Long id) {
        Product product = this.productService.retrieveSimpleProductByID(shopId, id);
        ProductVo productVo = CloneFactory.copy(new ProductVo(), product);
        return new ReturnObject(productVo);
    }

    @GetMapping("/products")
    public ReturnObject searchProductByName(@PathVariable Long shopId, @RequestParam String name) {
        List<Product> productList = null;
        productList = productService.retrieveProductByName(shopId, name);
        List<ProductVo> data = productList.stream().map(o->CloneFactory.copy(new ProductVo(), o)).collect(Collectors.toList());
        return new ReturnObject(data);
    }

    @PutMapping("/products/{id}")
    public ReturnObject modiProduct(@PathVariable Long shopId,@PathVariable Long id, @RequestBody @Validated(UpdateGroup.class) ProductDto productDto){
        Product product = CloneFactory.copy(new Product(), productDto);;
        product.setId(id);
        this.productService.modifyProduct(product);
        return OKRETURN;
    }

    @DeleteMapping("/products/{id}")
    public ReturnObject delProduct(@PathVariable("id") Long id) {
        productService.deleteProduct(id);
        return  OKRETURN;
    }


}
