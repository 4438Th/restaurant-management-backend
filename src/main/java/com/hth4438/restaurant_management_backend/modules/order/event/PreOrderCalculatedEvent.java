package com.hth4438.restaurant_management_backend.modules.order.event;

import java.math.BigDecimal;

public record PreOrderCalculatedEvent(
        String reservationId,
        BigDecimal preOrderTotalAmount) {
}
