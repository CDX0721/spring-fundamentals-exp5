package cn.edu.xmu.javaee.productwebflux.mapper;

import cn.edu.xmu.javaee.productwebflux.mapper.po.GoodsPo;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface GoodsPoRepository extends ReactiveCrudRepository<GoodsPo, Long> {
}
