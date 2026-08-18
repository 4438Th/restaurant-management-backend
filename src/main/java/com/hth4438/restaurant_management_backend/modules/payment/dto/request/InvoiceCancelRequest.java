package com.hth4438.restaurant_management_backend.modules.payment.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceCancelRequest {

    @Size(max = 255, message = "CANCEL_REASON_SIZE_INVALID")
    String reason;
}