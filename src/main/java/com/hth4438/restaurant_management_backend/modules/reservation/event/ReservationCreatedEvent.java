package com.hth4438.restaurant_management_backend.modules.reservation.event;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record ReservationCreatedEvent(
        ReservationPayload reservation,
        List<PreOrderItemPayload> preOrderItems
) {
    @Builder
    public record ReservationPayload(
            String id,
            String tableId,
            String customerId,
            String customerName,
            String customerPhone,
            BigDecimal depositAmount
    ) {
    }
    @Builder
    public record PreOrderItemPayload(
            String dishId,
            Integer quantity,
            String note
    ) {
    }
}
