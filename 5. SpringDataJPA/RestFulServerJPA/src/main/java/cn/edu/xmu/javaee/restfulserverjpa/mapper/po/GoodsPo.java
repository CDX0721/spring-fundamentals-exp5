package cn.edu.xmu.javaee.restfulserverjpa.mapper.po;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "goods_goods", schema = "oomall_demo")
public class GoodsPo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private Long relateProductId;

}