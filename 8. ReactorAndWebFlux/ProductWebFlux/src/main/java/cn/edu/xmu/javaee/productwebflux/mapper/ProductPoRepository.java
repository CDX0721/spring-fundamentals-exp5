package cn.edu.xmu.javaee.productwebflux.mapper;

import cn.edu.xmu.javaee.productwebflux.mapper.po.ProductPo;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface ProductPoRepository extends ReactiveCrudRepository<ProductPo, Long> {

    Flux<ProductPo> findByNameLike(String name);
}