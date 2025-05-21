package cn.edu.xmu.javaee.productdemomybatis.controller;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.javaee.productdemomybatis.controller.vo.ProductVo;
import cn.edu.xmu.javaee.productdemomybatis.controller.vo.CustomerProductVo;
import cn.edu.xmu.javaee.productdemomybatis.controller.dto.ProductDto;
import cn.edu.xmu.javaee.productdemomybatis.dao.bo.Product;
import cn.edu.xmu.javaee.productdemomybatis.service.ProductService;
import cn.edu.xmu.javaee.productdemomybatis.util.CloneFactory;
import cn.edu.xmu.javaee.productdemomybatis.util.RequestVariables;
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

import static cn.edu.xmu.javaee.productdemomybatis.util.Common.changeHttpStatus;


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
                                    @RequestBody @Validated(value = NewGroup.class) ProductDto dto, HttpServletRequest request, HttpServletResponse response) {
        Locale locale = request.getLocale();
        log.debug("createDraft: dto = {}, locale = {}",dto, locale);
        this.requestVariables.setLocale(locale);
        String authorization = request.getHeader("Authorization");
        UserToken user = JacksonUtil.toObj(authorization, UserToken.class);
        this.requestVariables.setUser(user);

        ReturnObject retObj = null;
        try{
            Product product = CloneFactory.copy(new Product(), dto);
            product.setShopId(shopId);
            Product retProduct = productService.createProduct(product);
            CustomerProductVo vo = CloneFactory.copy(new CustomerProductVo(), retProduct);
            retObj = new ReturnObject(ReturnNo.CREATED, messageSource.getMessage(ReturnNo.CREATED.getMessage(), null, locale), vo);
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
        }
        changeHttpStatus(retObj.getCode(), response);
        return  retObj;
    }

    @GetMapping("/products/{id}")
    public ReturnObject getProductById(@PathVariable Long shopId, @PathVariable("id") Long id,HttpServletRequest request, HttpServletResponse response) {
        Locale locale = request.getLocale();
        log.debug("getProductById: shopId = {}, id = {}, locale = {}",shopId, id,locale);
        this.requestVariables.setLocale(locale);
        UserToken user = JacksonUtil.toObj(request.getHeader("Authorization"), UserToken.class);
        this.requestVariables.setUser(user);
        ReturnObject retObj = null;
        try {

            Product product = productService.retrieveSimpleProductByID(shopId, id);
            ProductVo productVo = CloneFactory.copy(new ProductVo(), product);
            retObj = new ReturnObject(ReturnNo.OK, this.messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale), productVo);
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
            changeHttpStatus(e.getErrno(), response);
        }
        return  retObj;
    }



    @GetMapping("/products")
    public ReturnObject searchProductByName(@PathVariable Long shopId, @RequestParam String name,HttpServletRequest request, HttpServletResponse response) {
        Locale locale = request.getLocale();
        this.requestVariables.setLocale(locale);
        UserToken user = JacksonUtil.toObj(request.getHeader("Authorization"), UserToken.class);
        this.requestVariables.setUser(user);
        ReturnObject retObj = null;
        try{
            List<Product> productList = null;
            productList = productService.retrieveProductByName(shopId, name);
            List<ProductVo> data = productList.stream().map(o->CloneFactory.copy(new ProductVo(), o)).collect(Collectors.toList());
            retObj = new ReturnObject(ReturnNo.OK, this.messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale), data);
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
            changeHttpStatus(e.getErrno(), response);
        }
        return  retObj;
    }

    @PutMapping("/products/{id}")
    public ReturnObject modiProduct(@PathVariable Long id, @RequestBody @Validated(UpdateGroup.class) ProductDto productDto, HttpServletRequest request, HttpServletResponse response){
        ReturnObject retObj = null;
        Locale locale = request.getLocale();
        this.requestVariables.setLocale(locale);
        UserToken user = JacksonUtil.toObj(request.getHeader("Authorization"), UserToken.class);
        this.requestVariables.setUser(user);
        try{
            Product product = CloneFactory.copy(new Product(), productDto);;
            product.setId(id);
            productService.modifyProduct(product);
            retObj = new ReturnObject(ReturnNo.OK, this.messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale));
        }
        catch (BusinessException e){
            retObj = new ReturnObject(e.getErrno(), this.getI18nMessage(e,locale));
        }
        changeHttpStatus(retObj.getCode(), response);
        return  retObj;

    }

    @DeleteMapping("/products/{id}")
    public ReturnObject delProduct(@PathVariable("id") Long id, HttpServletRequest request, HttpServletResponse response) {
        ReturnObject retObj = null;
        Locale locale = request.getLocale();
        this.requestVariables.setLocale(locale);
        UserToken user = JacksonUtil.toObj(request.getHeader("Authorization"), UserToken.class);
        this.requestVariables.setUser(user);
        try{
            productService.deleteProduct(id);
            retObj = new ReturnObject(ReturnNo.OK, this.messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale));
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
