package cn.edu.xmu.javaee.productwebflux.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 商品草稿
 *
 */
@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDto {
    private String name;

    private Long originalPrice;

    private Long categoryId;

    private String unit;

    private String originPlace;
}
