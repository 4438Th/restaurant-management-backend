package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderUpdateRequest {

    OrderStatus status;

    String cancelReason;
}