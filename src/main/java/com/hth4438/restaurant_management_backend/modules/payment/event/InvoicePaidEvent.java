package com.hth4438.restaurant_management_backend.modules.payment.event;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;

import java.math.BigDecimal;

public record InvoicePaidEvent(
        String invoiceId,
        InvoiceType targetType,
        String targetId,
        BigDecimal amountPaid,
        InvoiceStatus currentStatus,
        PaymentMethod paymentMethod,
        String transactionRef
) {}