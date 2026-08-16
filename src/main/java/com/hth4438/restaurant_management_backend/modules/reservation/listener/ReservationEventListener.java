package com.hth4438.restaurant_management_backend.modules.reservation.listener;

import com.hth4438.restaurant_management_backend.exception.AppException;
import com.hth4438.restaurant_management_backend.exception.ErrorCode;
import com.hth4438.restaurant_management_backend.modules.order.event.PreOrderCalculatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.config.ReservationProperties;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReservationEventListener {

    TableReservationRepository reservationRepository;
    ReservationProperties reservationProperties;

    @EventListener
    public void handlePreOrderCalculated(PreOrderCalculatedEvent event) {
        TableReservation reservation = reservationRepository.findById(event.reservationId())
                .orElseThrow(() -> new AppException(ErrorCode.RESERVATION_RECORD_NOT_FOUND));

        BigDecimal seatDeposit = reservation.getDepositAmount();
        BigDecimal preOrderDeposit = event.preOrderTotalAmount().multiply(
                reservationProperties.getPreOrderDepositRate()
        );

        reservation.setDepositAmount(seatDeposit.add(preOrderDeposit));
        reservationRepository.save(reservation);
    }
}