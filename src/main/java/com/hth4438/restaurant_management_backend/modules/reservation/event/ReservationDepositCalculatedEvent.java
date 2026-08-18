package com.hth4438.restaurant_management_backend.modules.reservation.event;

import java.math.BigDecimal;

public record ReservationDepositCalculatedEvent(
        String reservationId,
        String customerName,
        String customerPhone,
        BigDecimal totalDepositAmount) {
}
