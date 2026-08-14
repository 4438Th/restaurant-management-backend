package com.hth4438.restaurant_management_backend.modules.reservation.event;

import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;

import java.util.List;

public record ReservationCreatedEvent(
        TableReservation reservation,
        List<PreOrderItemPayload> preOrderItems
) {
}
