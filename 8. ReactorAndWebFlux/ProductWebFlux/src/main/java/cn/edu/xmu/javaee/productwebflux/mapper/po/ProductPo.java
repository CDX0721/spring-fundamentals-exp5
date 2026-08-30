package cn.edu.xmu.javaee.productwebflux.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.*;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="goods_product")
public class ProductPo{
    @Id
    private Long id;

    private Long shopId;

    private Long categoryId;

    private Long templateId;

    private String name;

    private Long originalPrice;

    private Long weight;

    private String barcode;

    private String unit;

    private String originPlace;

    @InsertOnlyProperty
    private String creator;

    private String modifier;

    @InsertOnlyProperty
    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    private Byte status;

    private Integer commissionRatio;

    private Long shopLogisticId;

    private Long freeThreshold;
}