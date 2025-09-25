package cn.edu.xmu.javaee.productdemovalid.service;


import cn.edu.xmu.javaee.productdemovalid.dao.ProductDao;
import cn.edu.xmu.javaee.productdemovalid.dao.bo.Product;
import cn.edu.xmu.javaee.productdemovalid.service.vo.ProductVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductDao productDao;

    public ProductVo createDraft(Product draft){
        Product product =  this.productDao.insert(draft);
        ProductVo draftVo = ProductVo.builder().id(product.getId()).name(product.getName()).originalPrice(product.getOriginalPrice()).originPlace(product.getOriginPlace()).unit(product.getUnit()).weight(product.getWeight()).build();
        return draftVo;
    }

    public ProductVo retrieveProductByID(Long shopId, Long draftId){
        Product draft = this.productDao.findById(shopId, draftId);
        log.debug("getDraft: draft = {}", draft);
        ProductVo draftVo = ProductVo.builder().id(draft.getId()).name(draft.getName()).originalPrice(draft.getOriginalPrice()).originPlace(draft.getOriginPlace()).build();
        return draftVo;
    }

    public void delDraft(Long shopId, Long draftId){
        this.productDao.findById(shopId, draftId);
        this.productDao.deleteById(draftId);
    }

    public void updateDraft(Long shopId, Product draft){
        this.productDao.findById(shopId, draft.getId());
        this.productDao.updateById(draft);
    }
}
