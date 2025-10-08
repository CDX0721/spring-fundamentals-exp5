package cn.edu.xmu.javaee.productdemomybatis.dao.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品规格
 * @author Ming Qiu
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /**
     * 代理对象
     */
    private Integer id;

    private Integer shopId;

    private List<Product> otherProduct;

    private List<OnSale> onSaleList;

    private String name;

    private Integer originalPrice;

    private Integer weight;

    private String barcode;

    private String unit;

    private String originPlace;

    private Integer commissionRatio;

    private Integer freeThreshold;

    private Byte status;

    private String creator;

    private String modifier;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;
}
