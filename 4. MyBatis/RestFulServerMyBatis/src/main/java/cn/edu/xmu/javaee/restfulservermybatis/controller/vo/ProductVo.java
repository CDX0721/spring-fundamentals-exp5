//School of Informatics Xiamen University, GPL-3.0 license
package cn.edu.xmu.javaee.restfulservermybatis.controller.vo;

import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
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
public class ProductVo {

    private Long id;

    private Long shopId;

    private String skuSn;

    private String name;

    private Long originalPrice;

    private Long weight;

    private String barcode;

    private String unit;

    private String originPlace;

    private List<CustomerProductVo> otherProduct;

    private List<OnSaleVo> onsaleList;

    private IdNameTypeVo creator;

    private IdNameTypeVo modifier;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

}
