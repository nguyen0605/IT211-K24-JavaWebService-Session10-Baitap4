package com.example.bt4.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplyPromoRequest {

    @NotNull(message = "orderId không được để trống")
    private Long orderId;

    @NotNull(message = "promoCode không được để trống")
    @NotBlank(message = "promoCode không được là chuỗi rỗng")
    private String promoCode;
}
