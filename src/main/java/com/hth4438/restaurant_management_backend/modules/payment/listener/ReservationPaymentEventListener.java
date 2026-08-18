package com.hth4438.restaurant_management_backend.modules.payment.listener;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.dto.response.InvoiceResponse;
import com.hth4438.restaurant_management_backend.modules.payment.service.InvoiceService;
import com.hth4438.restaurant_management_backend.modules.reservation.event.InvoiceCreatedForReservationEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationCreatedEvent;
import com.hth4438.restaurant_management_backend.modules.reservation.event.ReservationDepositCalculatedEvent;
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
public class ReservationPaymentEventListener {
    InvoiceService invoiceService;
    ApplicationEventPublisher eventPublisher;

    @EventListener
    public void handleReservationDepositCalculated(ReservationDepositCalculatedEvent event) {
        InvoiceCreateRequest invoiceRequest = InvoiceCreateRequest.builder()
                .targetType(InvoiceType.RESERVATION_DEPOSIT)
                .targetId(event.reservationId())
                .customerName(event.customerName())
                .customerPhone(event.customerPhone())
                .subTotal(event.totalDepositAmount())
                .discountAmount(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .note("Thanh toán tiền cọc lịch đặt bàn #" + event.reservationId())
                .build();

        InvoiceResponse invoiceResponse = invoiceService.create(invoiceRequest);

        eventPublisher.publishEvent(new InvoiceCreatedForReservationEvent(event.reservationId(), invoiceResponse));
    }
}
