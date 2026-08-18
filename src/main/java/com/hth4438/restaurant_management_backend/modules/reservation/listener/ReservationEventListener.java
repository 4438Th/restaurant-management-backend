package com.hth4438.restaurant_management_backend.modules.reservation.listener;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.common.constant.business.TableStatus;
import com.hth4438.restaurant_management_backend.modules.order.event.PreOrderCalculatedEvent;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceFilterRequest;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoicePaidEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.config.ReservationProperties;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.ConfirmDepositRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.dto.request.TableReservationFilterRequest;
import com.hth4438.restaurant_management_backend.modules.reservation.entity.TableReservation;
import com.hth4438.restaurant_management_backend.modules.reservation.event.InvoiceCreatedForReservationEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationDepositCalculatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.repository.TableReservationRepository;
import com.hth4438.restaurant_management_backend.modules.reservation.service.TableReservationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReservationEventListener {
    TableReservationService reservationService;
    TableReservationRepository reservationRepository;
    ReservationProperties reservationProperties;

    ApplicationEventPublisher eventPublisher;

    @EventListener
    public void handlePreOrderCalculated(PreOrderCalculatedEvent event) {
        TableReservation reservation = reservationService.getEntityById(event.reservationId());

        BigDecimal seatDeposit = reservation.getDepositAmount();
        BigDecimal preOrderDeposit = event.preOrderTotalAmount().multiply(
                reservationProperties.getPreOrderDepositRate()
        );
        BigDecimal totalDeposit = seatDeposit.add(preOrderDeposit);
        reservation.setDepositAmount(totalDeposit);

        reservationRepository.save(reservation);
        eventPublisher.publishEvent(new ReservationDepositCalculatedEvent(
                reservation.getId(),
                reservation.getCustomerName(),
                reservation.getCustomerPhone(),
                totalDeposit
        ));
    }

    @EventListener
    public void handleInvoiceCreated(InvoiceCreatedForReservationEvent event) {
        TableReservation reservation = reservationService.getEntityById(event.reservationId());
        reservation.setInvoiceId(event.invoice().getId());
        reservationRepository.save(reservation);
    }

    @EventListener
    public void handleInvoicePaid(InvoicePaidEvent event) {
        if (event.targetType() == InvoiceType.RESERVATION_DEPOSIT) {
            ConfirmDepositRequest request = ConfirmDepositRequest.builder()
                    .paymentMethod(event.paymentMethod())
                    .depositAmount(event.amountPaid())
                    .transactionRef(event.transactionRef())
                    .build();
            reservationService.confirmDeposit(event.targetId(), request);
        }
    }

}