package cn.edu.xmu.javaee.productdemojpa.mapper.separate.po;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Entity
@Table(name = "goods_goods", schema = "oomall_demo")
public class GoodsPo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private Long relateProductId;

    private Long creatorId;

    private String creatorName;

    private Long modifierId;

    private String modifierName;

    @CreatedDate
    @Column(insertable = false, updatable = false)
    private LocalDateTime gmtCreate;

    @LastModifiedDate
    private LocalDateTime gmtModified;

}