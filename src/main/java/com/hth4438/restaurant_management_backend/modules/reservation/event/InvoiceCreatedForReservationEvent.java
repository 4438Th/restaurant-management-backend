package com.hth4438.restaurant_management_backend.modules.reservation.event;

import com.hth4438.restaurant_management_backend.modules.payment.dto.response.InvoiceResponse;

public record InvoiceCreatedForReservationEvent(
        String reservationId,
        InvoiceResponse invoice) {
}
