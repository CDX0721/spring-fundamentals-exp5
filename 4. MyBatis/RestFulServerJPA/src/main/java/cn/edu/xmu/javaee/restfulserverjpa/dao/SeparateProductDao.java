package cn.edu.xmu.javaee.restfulserverjpa.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.restfulserverjpa.dao.bo.Product;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.ProductPoMapper;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;
import cn.edu.xmu.javaee.restfulserverjpa.util.RequestVariables;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
@Repository("separate")
public class SeparateProductDao implements FindProduct {

    private final RequestVariables requestVariables;
    private final MessageSource messageSource;
    private final ProductPoMapper productPoMapper;
    private final OnSaleDao onSaleDao;

    /**
     * 分开的Entity对象
     * @param shopId 商铺id
     * @param productId 产品id
     * @return
     * @throws BusinessException
     */
    @Override
    public Product findById(Long shopId, Long productId) throws BusinessException {
        Product product = null;
        Locale locale = this.requestVariables.getLocale();
        try {
            Optional<ProductPo> ret = this.productPoMapper.findById(productId);
            ret.orElseThrow(()->
                    new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(new String[] {messageSource.getMessage("product", null, locale), productId.toString()})));
            ProductPo productPo = ret.get();
            product = this.getFullProduct(productPo);
            log.debug("findById: product = {}", product);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
        return product;
    }

    /**
     * 用MyBatis generator生成的代码实现关联的Product对象
     * @param shopId 商铺id 为PLATFROM则在全系统寻找，否则在商铺内寻找
     * @param name 名称
     * @return Product对象列表，带关联的Product返回
     */
    public List<Product> retrieveByName(Long shopId, String name) throws BusinessException {
        List<Product> productList = new ArrayList<>();
        ProductPoExample example = Common.createExampleByShopIdAndName(shopId, name);
        try {
            List<ProductPo> productPoList = productPoMapper.selectByExample(example);
            for (ProductPo po : productPoList) {
                Product product = this.getFullProduct(po);
                productList.add(product);
            }
            log.debug("retrieveByName: productList = {}", productList);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }

        return productList;
    }
}
