//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.restfulservermybatis.dao;


import cn.edu.xmu.javaee.restfulservermybatis.config.ApplicationConfig;
import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.model.UserToken;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.restfulservermybatis.dao.bo.Product;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.ProductPoMapper;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.po.ProductPo;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.po.ProductPoExample;
import cn.edu.xmu.javaee.restfulservermybatis.util.CloneFactory;
import cn.edu.xmu.javaee.restfulservermybatis.util.Common;
import cn.edu.xmu.javaee.restfulservermybatis.util.RequestVariables;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;
/**
 * @author Ming Qiu
 **/
@Repository
@Slf4j
@RequiredArgsConstructor
public class ProductDao implements FindProduct,InitializingBean {

    private final ProductPoMapper productPoMapper;
    private final MessageSource messageSource;
    private final RequestVariables requestVariables;
    private final ApplicationConfig applicationConfig;
    private final ApplicationContext applicationContext;

    private FindProduct findProduct;

    /**
     * 用名称寻找Product对象
     *
     * @param name 名称
     * @return Product对象列表，带关联的Product返回
     */
    public List<Product> retrieveSimpleProductByName(Long shopId, String name) throws BusinessException {
        List<Product> productList = new ArrayList<>();
        ProductPoExample example = Common.createExampleByShopIdAndName(shopId, name);
        try {
            List<ProductPo> productPoList = productPoMapper.selectByExample(example);
            for (ProductPo po : productPoList) {
                if (Objects.equals(shopId, po.getShopId()) || PLATFORM.equals(shopId)) {
                    Product product = CloneFactory.copy(new Product(), po);
                    productList.add(product);
                }
            }
            log.debug("retrieveSimpleProductByName: productList = {}", productList);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }

        return productList;
    }

    /**
     * 用id对象找Product对象
     *
     * @param shopId 商铺id
     * @param productId 产品id
     * @return Product对象，不关联的Product
     */
    public Product findSimpleProductById(Long shopId, Long productId) throws BusinessException {
        Product product = null;
        try {
            ProductPo productPo = this.findPoById(shopId,productId);
            product = CloneFactory.copy(new Product(), productPo);

            log.debug("retrieveProductByID: product = {}", product);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
        return product;
    }

    /**
     * 创建Product对象
     *
     * @param product 传入的Product对象
     * @return 返回对象ReturnObj
     */
    public Product createProduct(Product product) throws BusinessException {

        UserToken userToken = this.requestVariables.getUser();
        Product retObj = null;
        try {
            product.setCreatorId(userToken.getId());
            product.setCreatorName(userToken.getName());
            product.setGmtCreate(LocalDateTime.now());
            ProductPo po = CloneFactory.copy(new ProductPo(), product);
            int ret = productPoMapper.insertSelective(po);
            retObj = CloneFactory.copy(new Product(), po);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
        return retObj;
    }

    /**
     * 修改商品信息
     *
     * @param product 传入的product对象
     * @return void
     */
    public void modiProduct(Product product) throws BusinessException {
        Locale locale = requestVariables.getLocale();
        UserToken userToken = this.requestVariables.getUser();
        try {
            product.setGmtModified(LocalDateTime.now());
            product.setModifierId(userToken.getId());
            product.setModifierName(userToken.getName());
            ProductPo po = CloneFactory.copy(new ProductPo(), product);
            int ret = productPoMapper.updateByPrimaryKeySelective(po);
            if (ret == 0) {
                String[] objects = new String[]{messageSource.getMessage("product",null, locale), product.getId().toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(objects));
            }
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
    }

    /**
     * 删除商品，连带规格
     *
     * @param id 商品id
     * @return
     */
    public void deleteProduct(Long id) throws BusinessException {
        Locale locale = requestVariables.getLocale();
        try {
            int ret = productPoMapper.deleteByPrimaryKey(id);
            if (0 == ret) {
                String[] objects = new String[]{messageSource.getMessage("product",null, locale), id.toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(objects));
            }
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        String daoBean = this.applicationConfig.getMybatis();
        this.findProduct = applicationContext.getBean(daoBean, FindProduct.class);
    }

    @Override
    public Product findById(Long shopId, Long productId) throws BusinessException {
        return this.findProduct.findById(shopId, productId);
    }

    @Override
    public List<Product> retrieveByName(Long shopId, String name) throws BusinessException {
        return this.findProduct.retrieveByName(shopId, name);
    }

    private ProductPo findPoById(Long shopId, Long productId){
        Locale locale = this.requestVariables.getLocale();
        ProductPo productPo = this.productPoMapper.selectByPrimaryKey(productId);
        if (Objects.isNull(productPo)) {
            String[] objects = new String[] {messageSource.getMessage("product", null, locale), productId.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(objects));
        }
        if (!Objects.equals(shopId, productPo.getShopId()) && !PLATFORM.equals(shopId)){
            String[] objects = new String[] {messageSource.getMessage("product", null, locale), productId.toString(), shopId.toString()};
            throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(objects));
        }
        return productPo;
    }
}
