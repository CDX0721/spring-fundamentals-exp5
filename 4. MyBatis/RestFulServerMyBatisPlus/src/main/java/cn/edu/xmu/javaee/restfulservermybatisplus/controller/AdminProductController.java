//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.restfulservermybatisplus.controller;


import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.ReturnObject;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import cn.edu.xmu.javaee.restfulservermybatisplus.controller.dto.SimpleProductDraftDto;
import cn.edu.xmu.javaee.restfulservermybatisplus.controller.vo.ProductDraftVo;
import cn.edu.xmu.javaee.restfulservermybatisplus.dao.bo.ProductDraft;
import cn.edu.xmu.javaee.restfulservermybatisplus.service.ProductService;
import cn.edu.xmu.javaee.restfulservermybatisplus.util.RequestVariables;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Lookup;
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
public abstract class AdminProductController {

    private final ProductService productService;
    private final MessageSource messageSource;

    /**
     * 商铺管理员申请增加新的Product
     * @param shopId
     * @return
     */
    @PostMapping("/draftproducts")
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnObject createDraft(@PathVariable Long shopId,
                                    @RequestBody @Validated(value = NewGroup.class) ProductDraftVo vo, HttpServletRequest request) {
        Locale locale = request.getLocale();
        log.debug("createDraft: vo = {}, locale = {}",vo, locale);
        this.getRequestVariables().setLocale(locale);
        ProductDraft newDraft = ProductDraft.builder().name(vo.getName()).originalPrice(vo.getOriginalPrice()).originPlace(vo.getOriginPlace()).categoryId(vo.getCategoryId()).build();
        newDraft.setShopId(shopId);
        ProductDraft draft = this.productService.createDraft(newDraft);
        SimpleProductDraftDto draftDto = SimpleProductDraftDto.builder().id(draft.getId()).name(draft.getName()).originalPrice(draft.getOriginalPrice()).originPlace(draft.getOriginPlace()).build();
        return new ReturnObject(ReturnNo.CREATED, messageSource.getMessage(ReturnNo.CREATED.getMessage(), null, locale), draftDto);
    }

    /**
     * 管理员或店家物理删除审核中的Products
     * @param shopId
     * @param id
     * @return
     */
    @GetMapping("/draftproducts/{id}")
    public ReturnObject getProducts(@PathVariable Long shopId, @PathVariable Long id, HttpServletResponse response, HttpServletRequest request){
        Locale locale = request.getLocale();
        log.debug("getProducts: shopId = {}, id = {}, locale = {}",shopId, id,locale);
        this.getRequestVariables().setLocale(locale);
        ProductDraft draft;
        try {
            draft = this.productService.getDraft(shopId, id);
        }catch (BusinessException e){
            if (e.getErrno() == ReturnNo.RESOURCE_ID_NOTEXIST){
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }else if (e.getErrno() == ReturnNo.RESOURCE_ID_OUTSCOPE){
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
            String message = getI18nMessage(e, locale);
            return new ReturnObject(e.getErrno(), message);
        }

        SimpleProductDraftDto draftDto = SimpleProductDraftDto.builder().id(draft.getId()).name(draft.getName()).originalPrice(draft.getOriginalPrice()).originPlace(draft.getOriginPlace()).build();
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
        this.getRequestVariables().setLocale(locale);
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
    public ReturnObject modifyDraft(@PathVariable Long shopId, @PathVariable Long id, @RequestBody @Validated(value = UpdateGroup.class) ProductDraftVo vo, HttpServletResponse response, HttpServletRequest request){
        Locale locale = request.getLocale();
        this.getRequestVariables().setLocale(locale);
        ProductDraft updateDraft = ProductDraft.builder().name(vo.getName()).originalPrice(vo.getOriginalPrice()).originPlace(vo.getOriginPlace()).categoryId(vo.getCategoryId()).build();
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

    @Lookup
    protected abstract RequestVariables getRequestVariables();

}
