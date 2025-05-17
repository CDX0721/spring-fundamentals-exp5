package cn.edu.xmu.javaee.productdemo.controller.dto;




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
public class SimpleProductDto {
    Long id;
    String name;
    Long originalPrice;
    String originPlace;
}
