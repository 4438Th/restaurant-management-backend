package com.hth4438.restaurant_management_backend.modules.order.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderUpdateInfoRequest {

    String tableId;

    String reservationId;

    @Size(min = 2, max = 50, message = "USERNAME_SIZE_INVALID")
    String customerName;

    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String customerPhone;

    @Size(max = 255, message = "CANCEL_REASON_SIZE_INVALID")
    String cancelReason;
}