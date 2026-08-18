package com.hth4438.restaurant_management_backend.modules.payment.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceResponse {

    String id;
    String invoiceCode;

    InvoiceType targetType;
    String targetId;

    String customerId;
    String customerName;
    String customerPhone;

    BigDecimal subTotal;
    BigDecimal discountAmount;
    BigDecimal taxAmount;
    BigDecimal finalAmount;
    BigDecimal paidAmount;
    BigDecimal remainingAmount;

    InvoiceStatus status;
    String note;

    List<PaymentTransactionResponse> transactions;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}