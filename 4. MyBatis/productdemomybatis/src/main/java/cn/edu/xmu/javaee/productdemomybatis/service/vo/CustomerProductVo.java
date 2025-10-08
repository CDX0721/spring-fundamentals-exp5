//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.productdemomybatis.service.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品视图对象
 * @author Ming Qiu
 **/
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class CustomerProductVo {

    private Integer id;

    private Integer shopId;

    private String skuSn;

    private String name;

    private Integer originalPrice;

    private Integer weight;

    private Integer price;

    private String barcode;

    private String unit;

    private String originPlace;

    private Integer quantity;

    private Integer maxQuantity;

    private List<CustomerProductVo> otherProduct;
}
