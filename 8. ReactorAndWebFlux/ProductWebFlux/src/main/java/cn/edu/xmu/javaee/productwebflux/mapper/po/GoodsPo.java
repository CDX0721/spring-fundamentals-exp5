package cn.edu.xmu.javaee.productwebflux.mapper.po;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.InsertOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "goods_goods", schema = "oomall_demo")
public class GoodsPo {
    @Id
    private Long id;

    private Long productId;

    private Long relateProductId;

    @InsertOnlyProperty
    private String creator;

    private String modifier;

    @InsertOnlyProperty
    private LocalDateTime gmtCreate;

    private LocalDateTime gmtModified;

}