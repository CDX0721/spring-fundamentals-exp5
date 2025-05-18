package cn.edu.xmu.javaee.productdemojpaclone.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.util.CloneFactory;
import cn.edu.xmu.javaee.productdemojpaclone.controller.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemojpaclone.controller.vo.ProductVo;
import cn.edu.xmu.javaee.productdemojpaclone.dao.bo.Product;
import cn.edu.xmu.javaee.productdemojpaclone.service.ProductService;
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
    public ReturnObject getProductById(@PathVariable("id") Long id, HttpServletRequest request, HttpServletResponse response) {
        Locale locale = request.getLocale();
        log.debug("getProductById: id = {} " ,id);
        ReturnObject retObj = null;
        Product product = null;
        try {
            product = this.productService.retrieveProductByID(PLATFORM, id);
            CustomerProductVo customerProductVo = CloneFactory.copy(new CustomerProductVo(), product);
            CloneFactory.copy(customerProductVo, product.getOnSaleList().get(0));
            List<CustomerProductVo> others = product.getOtherProduct().stream().map(obj -> {
                CustomerProductVo vo = CloneFactory.copy(new CustomerProductVo(), obj);
                return vo;
            }).collect(Collectors.toList());
            customerProductVo.setOtherProduct(others);

            retObj = new ReturnObject(customerProductVo);
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
        }
        changeHttpStatus(retObj.getCode(), response);
        return  retObj;
    }



    @GetMapping("")
    public ReturnObject searchProductByName(@RequestParam String name, HttpServletRequest request, HttpServletResponse response) {
        Locale locale = request.getLocale();
        ReturnObject retObj = null;
        try{
            List<Product> productList = null;
            productList = productService.retrieveProductByName(PLATFORM, name);
            List<CustomerProductVo> data = productList.stream().map(o->CloneFactory.copy(new CustomerProductVo(),o)).collect(Collectors.toList());
            retObj = new ReturnObject(data);
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
        }
        changeHttpStatus(retObj.getCode(), response);
        return  retObj;
    }

    /**
     * 获得国际化的message
     * @param e 错误Exception
     * @return 国际化的信息
     */
    private String getI18nMessage(BusinessException e, Locale locale) {
        String message = e.getMessage();
        String errMsg = e.getErrno().getMessage();
        if (Objects.isNull(message)) {
            message = messageSource.getMessage(errMsg, null, locale);
        }else{
            log.debug("getI18nMessage: message = {}", message);
            List<String> obj = JacksonUtil.parseObjectList(message, String.class);
            if (Objects.nonNull(obj)) {
                message = messageSource.getMessage(errMsg, obj.toArray(), locale);
            }
        }
        return message;
    }

}
