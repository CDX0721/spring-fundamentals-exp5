package cn.edu.xmu.javaee.productsecurity.repository.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

/**
 * 商品 R2DBC 持久化实体。
 */
@Table("goods_product")
public record ProductEntity(
        @Id Long id,
        @Column("shop_id") Long shopId,
        @Column("category_id") Long categoryId,
        @Column("template_id") Long templateId,
        String name,
        @Column("original_price") Long originalPrice,
        Long weight,
        String barcode,
        String unit,
        @Column("origin_place") String originPlace,
        String creator,
        String modifier,
        @Column("gmt_create") LocalDateTime gmtCreate,
        @Column("gmt_modified") LocalDateTime gmtModified,
        Integer status,
        @Column("commission_ratio") Integer commissionRatio,
        @Column("shop_logistic_id") Long shopLogisticId,
        @Column("free_threshold") Long freeThreshold
) {
    public static ProductEntity draft(Long shopId, String operator) {
        return new ProductEntity(null, shopId, 0L, 0L, null, null, 1L,
                null, null, null, operator, null, LocalDateTime.now(), null,
                0, null, null, 0L);
    }
}
