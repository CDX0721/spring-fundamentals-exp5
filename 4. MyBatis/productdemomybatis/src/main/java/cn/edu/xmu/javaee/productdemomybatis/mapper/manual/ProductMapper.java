package cn.edu.xmu.javaee.productdemomybatis.mapper.manual;

import cn.edu.xmu.javaee.productdemomybatis.mapper.manual.po.ProductAllPo;

import java.util.List;

public interface ProductMapper {
    ProductAllPo getProductById(Integer id);
    List<ProductAllPo> getProductByName(String name);
    List<ProductAllPo> getProductByShopIdAndName(Integer shopId, String name);
}
