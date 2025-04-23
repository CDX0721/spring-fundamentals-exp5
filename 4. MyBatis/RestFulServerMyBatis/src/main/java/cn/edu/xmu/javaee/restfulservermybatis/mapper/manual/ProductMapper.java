package cn.edu.xmu.javaee.restfulservermybatis.mapper.manual;

import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.po.ProductPoExample;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.manual.po.ProductAllPo;

import java.util.List;

public interface ProductMapper {
    ProductAllPo getProductById(Long id);
    List<ProductAllPo> getProductByName(String name);
    List<ProductAllPo> getProductByShopIdAndName(Long shopId, String name);
}
