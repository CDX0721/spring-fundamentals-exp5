package cn.edu.xmu.javaee.productdemovalid.service.vo;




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
public class ProductVo {
    Long id;
    String name;
    Long originalPrice;
    String originPlace;
    private Long weight;
    private String barcode;
    private String unit;
}
