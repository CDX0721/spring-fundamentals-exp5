package cn.edu.xmu.javaee.chapter3.restfulserver.controller.dto;




import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SimpleProductDraftDto{
    Long id;
    String name;
    Long originalPrice;
    String originPlace;
}
