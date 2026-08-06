package com.hth4438.restaurant_management_backend.modules.order.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderItemStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItemResponse {

    String id;
    String orderId;

    String dishId;
    String dishName;
    String dishImage;

    Integer quantity;
    BigDecimal price;
    BigDecimal totalPrice;

    String note;
    String cancelReason;
    OrderItemStatus status;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}