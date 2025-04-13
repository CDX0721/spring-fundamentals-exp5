package cn.edu.xmu.javaee.restfulserverjpa.mapper;

import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductPoMapper extends JpaRepository<ProductPo, Long> {
}
