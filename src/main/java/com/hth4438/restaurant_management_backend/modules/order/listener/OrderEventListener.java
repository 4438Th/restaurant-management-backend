package com.hth4438.restaurant_management_backend.modules.order.listener;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.order.service.OrderService;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoicePaidEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCheckInEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderEventListener {

    OrderService orderService;

    @EventListener
    @Transactional
    public void handleReservationCreated(ReservationCreatedEvent event) {
        if (event.preOrderItems() == null || event.preOrderItems().isEmpty()) {
            return;
        }
        orderService.createPreOrderFromReservation(event.reservation(), event.preOrderItems());
    }

    @EventListener
    @Transactional
    public void handleReservationCheckIn(ReservationCheckInEvent event) {
        orderService.activateOrderOnCheckIn(event.reservation());
    }

    @EventListener
    @Transactional
    public void handleInvoicePaid(InvoicePaidEvent event) {
        if (event.targetType() == InvoiceType.ORDER) {
            orderService.completeOrderAfterPayment(event.targetId());
        }
    }
}