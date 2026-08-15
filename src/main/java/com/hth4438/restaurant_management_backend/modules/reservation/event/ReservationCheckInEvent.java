package com.hth4438.restaurant_management_backend.modules.reservation.event;

import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;

public record ReservationCheckInEvent(
        TableReservation reservation
) {
}
