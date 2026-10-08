package cn.edu.xmu.javaee.productdemojpaclone.dao.bo;


import cn.edu.xmu.clonefactory.CopyFrom;
import cn.edu.xmu.clonefactory.CopyNotNullTo;
import cn.edu.xmu.clonefactory.CopyTo;
import cn.edu.xmu.javaee.productdemojpaclone.mapper.join.po.JoinProductPo;
import cn.edu.xmu.javaee.productdemojpaclone.mapper.separate.po.ProductPo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品规格
 * @author Ming Qiu
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CopyFrom({ProductPo.class, JoinProductPo.class})
@CopyNotNullTo({ProductPo.class, JoinProductPo.class})
@CopyTo({ProductPo.class, JoinProductPo.class})
public class Product {

    /**
     * 代理对象
     */
    private Long id;

    private Long shopId;

    private List<Product> otherProduct;

    private List<OnSale> onSaleList;

    private String name;

    private Long originalPrice;

    private Long weight;

    private String barcode;

    private String unit;

    private String originPlace;

    private Integer commissionRatio;

    private Long freeThreshold;

    private Byte status;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;
}
