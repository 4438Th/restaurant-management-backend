package com.hth4438.restaurant_management_backend.modules.payment.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionStatus;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionType;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentTransactionResponse {

    String id;
    String transactionCode;
    String invoiceId;
    TransactionType type;
    BigDecimal amount;
    PaymentMethod paymentMethod;
    TransactionStatus status;
    String externalRefNo;
    String cashierId;
    String note;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
}