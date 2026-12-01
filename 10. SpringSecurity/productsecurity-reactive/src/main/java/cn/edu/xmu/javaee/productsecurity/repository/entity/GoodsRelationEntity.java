package cn.edu.xmu.javaee.productsecurity.repository.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 商品关联关系 R2DBC 持久化实体。
 */
@Table("goods_goods")
public record GoodsRelationEntity(
        @Id Long id,
        @Column("product_id") Long productId,
        @Column("relate_product_id") Long relateProductId,
        String creator,
        @Column("gmt_create") LocalDateTime gmtCreate,
        String modifier,
        @Column("gmt_modified") LocalDateTime gmtModified
) {
}
