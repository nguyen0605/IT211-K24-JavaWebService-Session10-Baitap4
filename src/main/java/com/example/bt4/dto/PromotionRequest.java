package com.example.bt4.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PromotionRequest {

    @NotNull(message = "code không được để trống")
    @NotBlank(message = "code không được là chuỗi rỗng")
    private String code;

    @NotNull(message = "discountPercent không được để trống")
    @Min(value = 1, message = "discountPercent phải từ 1 đến 100")
    @Max(value = 100, message = "discountPercent phải từ 1 đến 100")
    private Integer discountPercent;

    @NotNull(message = "isActive không được để trống")
    private Boolean isActive;
}
