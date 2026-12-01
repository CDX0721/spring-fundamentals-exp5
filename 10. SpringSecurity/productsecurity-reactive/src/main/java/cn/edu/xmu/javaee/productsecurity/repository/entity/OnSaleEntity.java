package cn.edu.xmu.javaee.productsecurity.repository.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 商品在售信息 R2DBC 持久化实体。
 */
@Table("goods_onsale")
public record OnSaleEntity(
        @Id Long id,
        @Column("shop_id") Long shopId,
        @Column("product_id") Long productId,
        Long price,
        @Column("begin_time") LocalDateTime beginTime,
        @Column("end_time") LocalDateTime endTime,
        Integer quantity,
        Integer type,
        String creator,
        String modifier,
        @Column("gmt_create") LocalDateTime gmtCreate,
        @Column("gmt_modified") LocalDateTime gmtModified,
        @Column("max_quantity") Integer maxQuantity,
        Integer invalid
) {
}
