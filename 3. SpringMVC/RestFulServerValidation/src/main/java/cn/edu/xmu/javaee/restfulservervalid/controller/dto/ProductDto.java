package cn.edu.xmu.javaee.restfulservervalid.controller.dto;




import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ProductDto {
    Long id;
    String name;
    Long originalPrice;
    String originPlace;
    private Long weight;
    private String barcode;
    private String unit;
    private String sku;
}
