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
public class OrderItemStatusUpdateRequest {

    @NotNull(message = "FIELD_REQUIRED")
    OrderItemStatus status;
}