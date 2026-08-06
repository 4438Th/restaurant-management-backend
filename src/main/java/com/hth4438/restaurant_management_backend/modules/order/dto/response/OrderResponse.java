package com.hth4438.restaurant_management_backend.modules.order.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderResponse {

    String id;

    String tableId;
    String tableName;

    String reservationId;

    String customerName;
    String customerPhone;
    OrderStatus status;
    BigDecimal totalAmount;
    String cancelReason;

    List<OrderItemResponse> items;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}