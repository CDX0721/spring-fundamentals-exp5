package cn.edu.xmu.javaee.productthymleaf.service;


import cn.edu.xmu.javaee.productthymleaf.dao.ProductDao;
import cn.edu.xmu.javaee.productthymleaf.dao.bo.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductDao productDao;

    public Product createDraft(Product draft){
        return this.productDao.insert(draft);
    }

    public Product getDraft(Long shopId, Long draftId){
        Product draft = this.productDao.findById(shopId, draftId);
        log.debug("getDraft: draft = {}", draft);
        return draft;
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
