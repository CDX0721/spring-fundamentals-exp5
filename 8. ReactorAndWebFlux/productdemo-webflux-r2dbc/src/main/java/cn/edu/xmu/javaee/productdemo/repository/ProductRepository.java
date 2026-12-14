package cn.edu.xmu.javaee.productdemo.repository;

import cn.edu.xmu.javaee.productdemo.repository.entity.ProductEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;

import java.util.Collection;

public interface ProductRepository extends R2dbcRepository<ProductEntity, Long> {

    @Query("""
            SELECT * FROM goods_product
            WHERE name LIKE CONCAT('%', :name, '%')
            ORDER BY id
            LIMIT 100
            """)
    Flux<ProductEntity> searchByName(@Param("name") String name);

    @Query("""
            SELECT * FROM goods_product
            WHERE shop_id = :shopId AND name LIKE CONCAT('%', :name, '%')
            ORDER BY id
            LIMIT 100
            """)
    Flux<ProductEntity> searchByShopIdAndName(@Param("shopId") Long shopId, @Param("name") String name);

    @Query("""
            SELECT * FROM goods_product
            WHERE id IN (:ids)
            ORDER BY id
            """)
    Flux<ProductEntity> findByIdInOrderByIdAsc(@Param("ids") Collection<Long> ids);

    /**
     * 关联商品列表为空时的第 4 条查询。Spring MVC 版（JPA）把空的 IN 列表改写成 1=0 之后照常发给数据库，
     * 这里保持同样的做法，保证两版在每个业务分支上执行的 SQL 条数相同（结果恒为空）。
     */
    @Query("""
            SELECT * FROM goods_product
            WHERE 1 = 0
            ORDER BY id
            """)
    Flux<ProductEntity> findNone();
}