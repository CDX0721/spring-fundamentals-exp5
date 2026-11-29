package cn.edu.xmu.javaee.productsecurity.mapper;

import cn.edu.xmu.javaee.productsecurity.mapper.po.GoodsPo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GoodsPoMapper extends JpaRepository<GoodsPo, Long> {
    List<GoodsPo> findByProductId(Long productId);

}
