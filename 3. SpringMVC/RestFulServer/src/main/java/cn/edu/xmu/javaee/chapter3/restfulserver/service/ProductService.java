package cn.edu.xmu.javaee.chapter3.restfulserver.service;


import cn.edu.xmu.javaee.chapter3.restfulserver.dao.bo.ProductDraft;
import cn.edu.xmu.javaee.chapter3.restfulserver.dao.ProductDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductService {

    private final ProductDao productDao;

    public ProductDraft createDraft(ProductDraft draft){
        return this.productDao.insert(draft);
    }

    public ProductDraft getDraft(Long shopId, Long draftId){
        ProductDraft draft = this.productDao.findById(shopId, draftId);
        log.debug("getDraft: draft = {}", draft);
        return draft;
    }

    public void delDraft(Long shopId, Long draftId){
        this.productDao.findById(shopId, draftId);
        this.productDao.deleteById(draftId);
    }

    public void updateDraft(Long shopId, ProductDraft draft){
        this.productDao.findById(shopId, draft.getId());
        this.productDao.updateById(draft);
    }
}
