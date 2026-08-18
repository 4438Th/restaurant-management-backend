package com.hth4438.restaurant_management_backend.modules.payment.listener;

import com.hth4438.restaurant_management_backend.modules.payment.dto.request.InvoiceCreateRequest;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoiceCreateEvent;
import com.hth4438.restaurant_management_backend.modules.payment.event.InvoicePaidEvent;
import com.hth4438.restaurant_management_backend.modules.payment.service.InvoiceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceEventListener {
    InvoiceService invoiceService;
    ApplicationEventPublisher eventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleInvoiceCreateEvent(InvoiceCreateEvent event) {
        InvoiceCreateRequest request = InvoiceCreateRequest.builder()
                .targetType(event.targetType())
                .targetId(event.targetId())
                .customerName(event.customerName())
                .customerPhone(event.customerPhone())
                .subTotal(event.subTotal())
                .discountAmount(event.discountAmount())
                .taxAmount(event.taxAmount())
                .note(event.note())
                .build();

        invoiceService.create(request);
    }
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleInvoicePaid(InvoicePaidEvent event) {
        log.info("Nhận sự kiện thanh toán hoàn tất cho Invoice ID: {}", event.invoiceId());

        invoiceService.markAsPaid(event.invoiceId(), event.amountPaid(),event.paymentMethod(), event.transactionRef());
    }
}
