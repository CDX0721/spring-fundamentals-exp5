package cn.edu.xmu.javaee.restfulservermybatis.dao;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.core.model.ReturnNo;
import cn.edu.xmu.javaee.core.util.JacksonUtil;
import cn.edu.xmu.javaee.restfulservermybatis.dao.bo.Product;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.po.ProductPoExample;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.manual.ProductMapper;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.manual.po.ProductAllPo;
import cn.edu.xmu.javaee.restfulservermybatis.util.CloneFactory;
import cn.edu.xmu.javaee.restfulservermybatis.util.RequestVariables;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.edu.xmu.javaee.core.model.Constants.PLATFORM;


@Slf4j
@RequiredArgsConstructor
public class MybatisProductDao implements FindProduct{

    private final MessageSource messageSource;
    private final RequestVariables requestVariables;
    private final ProductMapper productMapper;
    /**
     * 用手写的方式实现关联的Product
     * @param shopId 商铺id
     * @param productId 产品id
     * @return
     * @throws BusinessException
     */
    @Override
    public Product findById(Long shopId, Long productId) throws BusinessException {
        Product product = null;
        Locale locale = requestVariables.getLocale();
        log.debug("findById: shopId = {}, productId = {}, locale = {}", shopId, productId, locale);
        ProductPoExample example = new ProductPoExample();
        ProductPoExample.Criteria criteria = example.createCriteria();
        criteria.andIdEqualTo(productId);
        try {
            log.debug("findById: productMapper = {}", productMapper);
            List<ProductAllPo> productPoList = this.productMapper.getProductWithAll(example);
            log.debug("findById: productPoList = {}", productPoList);

            if (productPoList.size() == 0) {
                String[] objects = new String[] {messageSource.getMessage("product", null, locale), productId.toString()};
                throw new BusinessException(ReturnNo.RESOURCE_ID_NOTEXIST, JacksonUtil.toJson(objects));
            }else{
                ProductAllPo productPo = productPoList.get(0);
                if (!Objects.equals(shopId, productPo.getShopId()) && !PLATFORM.equals(shopId)){
                    String[] objects = new String[] {messageSource.getMessage("product", null, locale), productId.toString(), shopId.toString()};
                    throw new BusinessException(ReturnNo.RESOURCE_ID_OUTSCOPE, JacksonUtil.toJson(objects));
                }

            }

            product = CloneFactory.copy(new Product(), productPoList.get(0));
            log.debug("findById: product = {}", product);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
        return product;
    }

    /**
     * 用手写的方式实现关联的Product
     * @param shopId 商铺id 为PLATFROM则在全系统寻找，否则在商铺内寻找
     * @param name 名称
     * @return
     * @throws BusinessException
     */
    @Override
    public List<Product> retrieveByName(Long shopId, String name) throws BusinessException {
        log.debug("retrieveByName: productMapper = {}", productMapper);
        List<Product> productList;
        ProductPoExample example = new ProductPoExample();
        ProductPoExample.Criteria criteria = example.createCriteria();
        criteria.andNameEqualTo(name);
        try {
            List<ProductAllPo> productPoList = this.productMapper.getProductWithAll(example);
            productList = productPoList.stream().map(o -> CloneFactory.copy(new Product(), o)).collect(Collectors.toList());
            log.debug("retrieveByName: productList = {}", productList);
        } catch (DataAccessException e) {
            log.error(e.getMessage());
            throw new BusinessException(ReturnNo.INTERNAL_SERVER_ERR, e.getMessage());
        }
        return productList;
    }

}
