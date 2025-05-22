package cn.edu.xmu.javaee.productdemojpaclone.controller.vo;

import cn.edu.xmu.javaee.core.clonefactory.CopyFrom;
import cn.edu.xmu.javaee.core.model.IdNameTypeVo;
import cn.edu.xmu.javaee.productdemojpaclone.dao.bo.OnSale;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString
@CopyFrom({OnSale.class})
public class OnSaleVo {
    private Long id;

    private Long price;

    private LocalDateTime beginTime;

    private LocalDateTime endTime;

    private Integer quantity;

    private Integer maxQuantity;

    private String skuSn;

    private IdNameTypeVo creator;

    private IdNameTypeVo modifier;

    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;
}
