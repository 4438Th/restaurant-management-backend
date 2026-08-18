package com.hth4438.restaurant_management_backend.modules.payment.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentTransactionCreateRequest {

    @NotBlank(message = "FIELD_REQUIRED")
    String invoiceId;

    @Builder.Default
    TransactionType type = TransactionType.PAYMENT;

    @NotNull(message = "FIELD_REQUIRED")
    @DecimalMin(value = "0.01", message = "AMOUNT_INVALID")
    BigDecimal amount;

    @NotNull(message = "FIELD_REQUIRED")
    PaymentMethod paymentMethod;

    String externalRefNo;

    String cashierId;

    @Size(max = 255, message = "NOTE_SIZE_EXCEEDED")
    String note;
}