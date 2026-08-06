package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItemUpdateRequest {

    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "DISH_PRICE_NEGATIVE")
    Integer quantity;

    OrderItemStatus status;

    String note;

    String cancelReason;
}