//School of Informatics Xiamen University, GPL-3.0 license

package cn.edu.xmu.javaee.productthymleaf.dao.bo;

import lombok.*;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@ToString(callSuper = true)
public class Product implements Serializable {

    private Long id;

    private String name;

    private Long originalPrice;

    private String originPlace;

    private Long categoryId;

    private Long productId;

    private Long shopId;
}
