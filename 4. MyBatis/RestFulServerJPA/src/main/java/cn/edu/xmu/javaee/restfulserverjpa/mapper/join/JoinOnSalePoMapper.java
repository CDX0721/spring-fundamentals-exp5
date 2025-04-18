package cn.edu.xmu.javaee.restfulserverjpa.mapper.join;

import cn.edu.xmu.javaee.restfulserverjpa.mapper.join.po.JoinOnSalePo;
import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.OnSalePo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JoinOnSalePoMapper extends JpaRepository<JoinOnSalePo, Long> {

    List<JoinOnSalePo> findByProductIdEqualsAndBeginBeforeAndEndTimeAfter(Long productId, LocalDateTime time, Pageable pageable);

}
