package com.hth4438.restaurant_management_backend.modules.payment.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.InvoiceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceCreateRequest {

    @NotNull(message = "FIELD_REQUIRED")
    InvoiceType targetType;

    @NotBlank(message = "FIELD_REQUIRED")
    String targetId;

    String customerId;

    @Size(min = 2, max = 50, message = "USERNAME_SIZE_INVALID")
    String customerName;

    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String customerPhone;

    @NotNull(message = "FIELD_REQUIRED")
    @DecimalMin(value = "0.0", message = "AMOUNT_INVALID")
    BigDecimal subTotal;

    @DecimalMin(value = "0.0", message = "AMOUNT_INVALID")
    BigDecimal discountAmount;

    @DecimalMin(value = "0.0", message = "AMOUNT_INVALID")
    BigDecimal taxAmount;

    @Size(max = 500, message = "NOTE_SIZE_EXCEEDED")
    String note;
}