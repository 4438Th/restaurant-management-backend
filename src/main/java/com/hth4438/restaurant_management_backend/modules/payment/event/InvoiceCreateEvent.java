package com.hth4438.restaurant_management_backend.modules.payment.event;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import lombok.Builder;

import java.math.BigDecimal;
@Builder(toBuilder = true)
public record InvoiceCreateEvent(
        InvoiceType targetType,
        String targetId,
        String customerName,
        String customerPhone,
        BigDecimal subTotal,
        BigDecimal discountAmount,
        BigDecimal taxAmount,
        String note
) {
}
