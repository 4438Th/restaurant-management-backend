package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItemCreateRequest {

    @NotBlank(message = "FIELD_REQUIRED")
    String dishId;

    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "DISH_PRICE_NEGATIVE")
    Integer quantity;

    @NotNull(message = "FIELD_REQUIRED")
    BigDecimal price;

    String note;
}