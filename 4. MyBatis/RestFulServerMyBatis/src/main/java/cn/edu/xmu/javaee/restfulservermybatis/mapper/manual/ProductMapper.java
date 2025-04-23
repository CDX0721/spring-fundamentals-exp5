package cn.edu.xmu.javaee.restfulservermybatis.mapper.manual;

import cn.edu.xmu.javaee.restfulservermybatis.mapper.generator.po.ProductPoExample;
import cn.edu.xmu.javaee.restfulservermybatis.mapper.manual.po.ProductAllPo;

import java.util.List;

public interface ProductMapper {
    List<ProductAllPo> getProductById(Long id);
    List<ProductAllPo> getProductByName(String name);
}
