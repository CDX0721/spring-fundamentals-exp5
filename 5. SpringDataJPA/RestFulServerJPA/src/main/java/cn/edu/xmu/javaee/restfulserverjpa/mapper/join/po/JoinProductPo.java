package cn.edu.xmu.javaee.restfulserverjpa.mapper.join.po;

import cn.edu.xmu.javaee.restfulserverjpa.mapper.po.ProductPo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品规格
 * @author Ming Qiu
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="goods_product")
@ToString
public class JoinProductPo {

    /**
     * 代理对象
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long shopId;

    @ManyToMany
    @JoinTable(name = "goods_goods",
                joinColumns = @JoinColumn(name="product_id"),
                inverseJoinColumns = @JoinColumn(name = "relate_product_id"))
    @ToString.Exclude
    private List<ProductPo> otherProduct;

    @OneToMany(mappedBy = "product")
    @ToString.Exclude
    private List<JoinOnSalePo> onSaleList;

    private String skuSn;

    private String name;

    private Long originalPrice;

    private Long weight;

    private String barcode;

    private String unit;

    private String originPlace;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    @CreatedDate
    @Column(insertable = false, updatable = false)
    private LocalDateTime gmtCreate;

    @LastModifiedDate
    private LocalDateTime gmtModified;

    private Integer commissionRatio;

    private Long freeThreshold;

    private Byte status;

}
