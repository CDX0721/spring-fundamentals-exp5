package cn.edu.xmu.javaee.productwebflux.mapper.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name="goods_onsale")

public class OnSalePo {

    @Id
    private Long id;

    private Long shopId;

    private Long productId;

    private Long price;

    private LocalDateTime beginTime;

    private LocalDateTime endTime;

    private Integer quantity;

    private Byte type;

    @InsertOnlyProperty
    private String creator;

    private String modifier;

    @InsertOnlyProperty
    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;


    private Integer maxQuantity;

    private Byte invalid;

}