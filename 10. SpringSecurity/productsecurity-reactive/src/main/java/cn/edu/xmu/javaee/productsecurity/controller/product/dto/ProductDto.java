package cn.edu.xmu.javaee.productsecurity.controller.product.dto;

import cn.edu.xmu.javaee.core.validation.NewGroup;
import cn.edu.xmu.javaee.core.validation.UpdateGroup;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * 管理端商品请求 DTO，仅在 Controller 层使用。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductDto(
        @NotBlank(groups = NewGroup.class, message = "商品名称不能为空")
        @Size(max = 128, groups = {NewGroup.class, UpdateGroup.class})
        String name,

        @PositiveOrZero(groups = {NewGroup.class, UpdateGroup.class})
        Long originalPrice,

        @PositiveOrZero(groups = {NewGroup.class, UpdateGroup.class})
        Long weight,

        @Size(max = 128, groups = {NewGroup.class, UpdateGroup.class})
        String barcode,

        @Size(max = 64, groups = {NewGroup.class, UpdateGroup.class})
        String unit,

        @Size(max = 128, groups = {NewGroup.class, UpdateGroup.class})
        String originPlace
) {
}
