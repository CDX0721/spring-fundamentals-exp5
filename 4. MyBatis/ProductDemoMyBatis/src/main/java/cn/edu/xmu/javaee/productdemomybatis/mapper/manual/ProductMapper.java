package cn.edu.xmu.javaee.productdemomybatis.mapper.manual;

import cn.edu.xmu.javaee.productdemomybatis.mapper.manual.po.ProductAllPo;

import java.util.List;

public interface ProductMapper {
    ProductAllPo getProductById(Long id);
    List<ProductAllPo> getProductByName(String name);
    List<ProductAllPo> getProductByShopIdAndName(Long shopId, String name);
}
