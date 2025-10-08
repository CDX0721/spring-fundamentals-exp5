package cn.edu.xmu.javaee.productdemomybatis.mapper.manual.po;

import cn.edu.xmu.javaee.productdemomybatis.mapper.generator.po.OnSalePo;
import cn.edu.xmu.javaee.productdemomybatis.mapper.generator.po.ProductPo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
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
public class ProductAllPo {

    /**
     * 代理对象
     */
    private Integer id;

    private Integer shopId;

    private List<ProductPo> otherProduct;

    private List<OnSalePo> onSaleList;

    private String name;

    private Integer originalPrice;

    private Integer weight;

    private String barcode;

    private String unit;

    private String originPlace;

    private String creator;

    private String modifier;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

    private Integer commissionRatio;

    private Integer freeThreshold;

    private Byte status;

}
