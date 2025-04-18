package cn.edu.xmu.javaee.restfulserverjpa.mapper.join;

import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JoinProductPoMapper extends JpaRepository<ProductPo, Long> {
}
