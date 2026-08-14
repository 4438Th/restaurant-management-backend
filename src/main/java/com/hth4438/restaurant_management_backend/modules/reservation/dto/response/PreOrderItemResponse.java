package com.hth4438.restaurant_management_backend.modules.reservation.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PreOrderItemResponse {
    String dishId;
    String dishName;
    Integer quantity;
    BigDecimal price;
    String note;
}
