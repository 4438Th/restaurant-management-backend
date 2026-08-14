package com.hth4438.restaurant_management_backend.modules.reservation.event;

public record PreOrderItemPayload(
        String menuItemId,
        Integer quantity,
        String note) {
}
