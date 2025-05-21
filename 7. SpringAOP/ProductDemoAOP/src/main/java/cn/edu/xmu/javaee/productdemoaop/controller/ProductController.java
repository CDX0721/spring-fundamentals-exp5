package cn.edu.xmu.javaee.productdemoaop.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.productdemoaop.controller.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemoaop.dao.bo.Product;
import cn.edu.xmu.javaee.productdemoaop.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
import static cn.edu.xmu.javaee.core.util.Common.changeHttpStatus;

/**
 * 商品控制器
 * @author Ming Qiu
 */
@RestController /*Restful的Controller对象*/
@RequestMapping(value = "/products", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class ProductController {

    private final  ProductService productService;
    private final MessageSource messageSource;

    @GetMapping("{id}")
    public ReturnObject getProductById(@PathVariable("id") Long id) {
        Product product = this.productService.retrieveProductByID(PLATFORM, id);
        CustomerProductVo customerProductVo = CloneFactory.copy(new CustomerProductVo(), product);
        CloneFactory.copy(customerProductVo, product.getOnSaleList().get(0));
        List<CustomerProductVo> others = product.getOtherProduct().stream().map(obj -> {
            CustomerProductVo vo = CloneFactory.copy(new CustomerProductVo(), obj);
            return vo;
        }).collect(Collectors.toList());
        customerProductVo.setOtherProduct(others);

        return new ReturnObject(customerProductVo);
    }

    @GetMapping("")
    public ReturnObject searchProductByName(@RequestParam String name) {
        List<Product> productList = this.productService.retrieveProductByName(PLATFORM, name);
        List<CustomerProductVo> data = productList.stream().map(o->CloneFactory.copy(new CustomerProductVo(),o)).collect(Collectors.toList());
        return new ReturnObject(data);
    }
}
