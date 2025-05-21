package cn.edu.xmu.javaee.productdemomybatis.service;

import cn.edu.xmu.javaee.core.exception.BusinessException;
import cn.edu.xmu.javaee.productdemomybatis.dao.ProductDao;
import cn.edu.xmu.javaee.productdemomybatis.dao.bo.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class ProductService {

    private final ProductDao productDao;

    /**
     * 获取某个商品信息，仅展示相关内容
     *
     * @param id 商品id
     * @return 商品对象
     */
    public Product retrieveProductByID(Long shopId, Long id) throws BusinessException {
        log.debug("findProductById: shopId = {}, id = {}",shopId, id);
        return this.productDao.findById(shopId, id);
    }


    public Product retrieveSimpleProductByID(Long shopId, Long id) throws BusinessException {
        log.debug("retrieveSimpleProductByID: shopId = {}, id = {}",shopId, id);
        return this.productDao.findSimpleProductById(shopId, id);
    }

    /**
     * 用商品名称搜索商品
     * @param shopId 商铺id
     * @param name 商品名称
     *
     * @return 商品对象
     */
    public List<Product> retrieveProductByName(Long shopId, String name) throws BusinessException{
        return this.productDao.retrieveByName(shopId, name);
    }

    /**
     * 新增商品
     * @param product 新商品信息
     * @return 新商品
     */
    public Product createProduct(Product product) throws BusinessException{
        return this.productDao.insert(product);
    }


    /**
     * 修改商品
     * @param product 修改商品信息
     */
    public void modifyProduct(Product product) throws BusinessException{
        this.productDao.update(product);
    }

    /** 删除商品
     * @param id 商品id
     * @return 删除是否成功
     */
    public void deleteProduct(Long id) throws BusinessException {
        this.productDao.delete(id);
    }
}
