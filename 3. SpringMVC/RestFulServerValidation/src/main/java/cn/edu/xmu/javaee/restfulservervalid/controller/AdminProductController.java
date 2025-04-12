//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.restfulservervalid.controller;


import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.javaee.restfulservervalid.controller.dto.ProductDto;
import cn.edu.xmu.javaee.restfulservervalid.controller.vo.ProductVo;
import cn.edu.xmu.javaee.restfulservervalid.dao.bo.Product;
import cn.edu.xmu.javaee.restfulservervalid.service.ProductService;
import cn.edu.xmu.javaee.restfulservervalid.util.RequestVariables;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 商品控制器
 * @author Ming Qiu
 */
@RestController
@RequestMapping(value = "/shops/{shopId}", produces = "application/json;charset=UTF-8")
@Slf4j
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final MessageSource messageSource;
    private final RequestVariables requestVariables;

    /**
     * 商铺管理员申请增加新的Product
     * @param shopId
     * @return
     */
    @PostMapping("/draftproducts")
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnObject createDraft(@PathVariable Long shopId,
                                    @RequestBody @Validated(value = NewGroup.class) ProductVo vo, HttpServletRequest request) {
        Locale locale = request.getLocale();
        log.debug("createDraft: vo = {}, locale = {}",vo, locale);
        this.requestVariables.setLocale(locale);
        Product newDraft = Product.builder().name(vo.getName()).originalPrice(vo.getOriginalPrice()).originPlace(vo.getOriginPlace()).weight(vo.getWeight()).unit(vo.getUnit()).originPlace(vo.getOriginPlace()).barcode(vo.getBarcode()).build();
        newDraft.setShopId(shopId);
        Product draft = this.productService.createDraft(newDraft);
        ProductDto draftDto = ProductDto.builder().id(draft.getId()).name(draft.getName()).originalPrice(draft.getOriginalPrice()).originPlace(draft.getOriginPlace()).unit(draft.getUnit()).weight(draft.getWeight()).build();
        return new ReturnObject(ReturnNo.CREATED, messageSource.getMessage(ReturnNo.CREATED.getMessage(), null, locale), draftDto);
    }

    /**
     * 管理员或店家物理删除审核中的Products
     * @param shopId
     * @param id
     * @return
     */
    @GetMapping("/draftproducts/{id}")
    public ReturnObject getProductById(@PathVariable Long shopId, @PathVariable Long id, HttpServletResponse response, HttpServletRequest request){
        Locale locale = request.getLocale();
        log.debug("getProductById: shopId = {}, id = {}, locale = {}",shopId, id,locale);
        this.requestVariables.setLocale(locale);
        Product draft;
        try {
            draft = this.productService.retrieveProductByID(shopId, id);
        }catch (BusinessException e){
            if (e.getErrno() == ReturnNo.RESOURCE_ID_NOTEXIST){
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }else if (e.getErrno() == ReturnNo.RESOURCE_ID_OUTSCOPE){
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            String message = getI18nMessage(e, locale);
            return new ReturnObject(e.getErrno(), message);
        }

        ProductDto draftDto = ProductDto.builder().id(draft.getId()).name(draft.getName()).originalPrice(draft.getOriginalPrice()).originPlace(draft.getOriginPlace()).build();
        return new ReturnObject(ReturnNo.OK, messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale), draftDto);
    }


    /**
     * 管理员或店家物理删除审核中的Products
     * @param shopId
     * @param id
     * @return
     */
    @DeleteMapping("/draftproducts/{id}")
    public ReturnObject delProducts(@PathVariable Long shopId, @PathVariable Long id, HttpServletResponse response, HttpServletRequest request){
        Locale locale = request.getLocale();
        this.requestVariables.setLocale(locale);
        try {
            this.productService.delDraft(shopId, id);
        }catch (BusinessException e){
            if (e.getErrno() == ReturnNo.RESOURCE_ID_NOTEXIST){
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }else if (e.getErrno() == ReturnNo.RESOURCE_ID_OUTSCOPE){
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            String message = getI18nMessage(e, locale);
            return new ReturnObject(e.getErrno(), message);
        }
        return new ReturnObject(ReturnNo.OK, messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale));
    }

    /**
     * 管理员或店家修改审核中的Products
     * @param shopId
     * @param id
     * @param vo
     * @return
     */
    @PutMapping("/draftproducts/{id}")
    public ReturnObject modifyDraft(@PathVariable Long shopId, @PathVariable Long id, @RequestBody @Validated(value = UpdateGroup.class) ProductVo vo, HttpServletResponse response, HttpServletRequest request){
        Locale locale = request.getLocale();
        this.requestVariables.setLocale(locale);
        Product updateDraft = Product.builder().name(vo.getName()).originalPrice(vo.getOriginalPrice()).originPlace(vo.getOriginPlace()).weight(vo.getWeight()).unit(vo.getUnit()).originPlace(vo.getOriginPlace()).barcode(vo.getBarcode()).build();
        updateDraft.setId(id);
        try {
            this.productService.updateDraft(shopId, updateDraft);
        }catch (BusinessException e){
            if (e.getErrno() == ReturnNo.RESOURCE_ID_NOTEXIST){
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }else if (e.getErrno() == ReturnNo.RESOURCE_ID_OUTSCOPE){
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            String message = getI18nMessage(e, locale);
            return new ReturnObject(e.getErrno(), message);
        }
        return new ReturnObject(ReturnNo.OK, messageSource.getMessage(ReturnNo.OK.getMessage(), null, locale));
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
            List<String> obj = JacksonUtil.parseObjectList(message, String.class);
            message = messageSource.getMessage(errMsg, obj.toArray(), locale);
        }
        return message;
    }
}
