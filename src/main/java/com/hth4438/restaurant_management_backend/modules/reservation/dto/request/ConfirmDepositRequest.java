package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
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
public class ConfirmDepositRequest {
    @NotNull(message = "FIELD_REQUIRED")
    @DecimalMin(value = "1000", message = "DEPOSIT_AMOUNT_INVALID")
    BigDecimal depositAmount;

    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 50, message = "PAYMENT_METHOD_INVALID")
    PaymentMethod paymentMethod;

    @Size(max = 100, message = "TRANSACTION_REF_TOO_LONG")
    String transactionRef;
}
