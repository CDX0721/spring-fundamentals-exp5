package cn.edu.xmu.javaee.productdemojpaclone.mapper;

import cn.edu.xmu.javaee.productdemojpaclone.mapper.po.GoodsPo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoodsPoMapper extends JpaRepository<GoodsPo, Long> {
    List<GoodsPo> findByProductId(Long productId);

}
