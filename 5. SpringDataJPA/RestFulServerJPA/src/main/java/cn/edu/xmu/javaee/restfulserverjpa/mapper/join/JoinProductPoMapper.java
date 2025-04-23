package cn.edu.xmu.javaee.restfulserverjpa.mapper.join;

import cn.edu.xmu.javaee.restfulserverjpa.mapper.join.po.JoinProductPo;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JoinProductPoMapper extends JpaRepository<JoinProductPo, Long> {
    List<JoinProductPo> findByName(String name, Pageable pageable);
    List<JoinProductPo> findByShopIdAndName(Long shopId, String name, Pageable pageable);
}
