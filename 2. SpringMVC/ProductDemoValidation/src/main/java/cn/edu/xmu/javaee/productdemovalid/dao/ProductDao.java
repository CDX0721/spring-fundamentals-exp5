package cn.edu.xmu.javaee.productdemovalid.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.productdemovalid.dao.bo.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Repository;

import java.util.Locale;

@Repository
@Slf4j
@RequiredArgsConstructor
public class ProductDao {

    private final MessageSource messageSource;

    /**
     * 插入产品信息
     * @param draft 产品信息
     * @return
     */
    public Product insert(Product draft){
        log.debug("insert: product =  {}", draft);
        draft.setId(1L);
        return draft;
    }

    /**
     * 按照id找到产品信息
     * @param shopId 商铺id
     * @param id 产品id
     * @return
     * @throws BusinessException
     */
    public Product findById(Long shopId, Long id) throws BusinessException{
        Locale locale = LocaleContextHolder.getLocale();
        if (1L != id) {
            log.debug("findById: shopId={}, id={}", shopId, id);
            String[] objects = new String[] {messageSource.getMessage("productapplication", null, locale), id.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(objects));
        } else{
            if (2L != shopId){
                String[] objects = new String[] {"${productapplication}", id.toString(), shopId.toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(objects));
            }else {
                return Product.builder().id(1L).name("测试1").originalPrice(100L).originPlace("厦门").categoryId(2L).shopId(2L).productId(100L).unit("台").build();
            }
        }
    }

    /**
     * 删除产品信息
     * @param id
     */
    public void deleteById(Long id){
        return;
    }

    /**
     * 修改产品信息
     * @param draft
     */
    public void updateById(Product draft){
        return;
    }

}
