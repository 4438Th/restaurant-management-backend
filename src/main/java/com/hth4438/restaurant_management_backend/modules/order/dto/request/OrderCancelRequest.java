package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderCancelRequest {

    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 255, message = "CANCEL_REASON_INVALID_SIZE")
    String cancelReason;
}