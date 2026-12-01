package cn.edu.xmu.javaee.productsecurity.repository;

import cn.edu.xmu.javaee.productsecurity.repository.entity.OnSaleEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

/**
 * 商品在售信息响应式数据访问接口。
 */
public interface OnSaleRepository extends R2dbcRepository<OnSaleEntity, Long> {

    @Query("""
            SELECT * FROM goods_onsale
            WHERE product_id = :productId
              AND begin_time <= :now
              AND end_time > :now
            ORDER BY end_time DESC
            LIMIT 100
            """)
    Flux<OnSaleEntity> findActiveByProductId(@Param("productId") Long productId,
                                             @Param("now") LocalDateTime now);

    @Modifying
    @Query("DELETE FROM goods_onsale WHERE product_id = :productId")
    Mono<Void> deleteAllByProductId(@Param("productId") Long productId);
}
