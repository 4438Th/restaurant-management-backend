package com.hth4438.restaurant_management_backend.modules.order.listener;

import com.hth4438.restaurant_management_backend.common.constant.business.OrderStatus;
import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.order.repository.OrderRepository;
import com.hth4438.restaurant_management_backend.modules.order.service.OrderItemService;
import com.hth4438.restaurant_management_backend.modules.reservation.config.ReservationProperties;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderEventListener {

    OrderRepository orderRepository;
    OrderItemService orderItemService;
    TableReservationRepository reservationRepository;
    ReservationProperties reservationProperties;

    @EventListener
    @Transactional
    public void handleReservationCreated(ReservationCreatedEvent event) {
        if (event.preOrderItems() == null || event.preOrderItems().isEmpty()) {
            return;
        }

        TableReservation reservation = event.reservation();

        Order preOrder = Order.builder()
                .table(reservation.getTable())
                .reservation(reservation)
                .customerName(reservation.getCustomerName())
                .customerPhone(reservation.getCustomerPhone())
                .status(OrderStatus.PRE_ORDER)
                .totalAmount(BigDecimal.ZERO)
                .depositAmount(BigDecimal.ZERO)
                .build();

        Order savedOrder = orderRepository.save(preOrder);

        List<OrderItemCreateRequest> orderItems = event.preOrderItems().stream()
                .map(payload -> OrderItemCreateRequest.builder()
                        .dishId(payload.menuItemId())
                        .quantity(payload.quantity())
                        .note(payload.note())
                        .build())
                .toList();

        orderItemService.createBatch(savedOrder.getId(), orderItems);

        Order updatedOrder = orderRepository.findById(savedOrder.getId()).orElseThrow();
        BigDecimal foodDeposit = updatedOrder.getTotalAmount()
                .multiply(reservationProperties.getFoodDepositRate());

        BigDecimal totalDeposit = reservation.getDepositAmount().add(foodDeposit);

        updatedOrder.setDepositAmount(totalDeposit);
        orderRepository.save(updatedOrder);

        reservation.setDepositAmount(totalDeposit);
        reservationRepository.save(reservation);
    }
}