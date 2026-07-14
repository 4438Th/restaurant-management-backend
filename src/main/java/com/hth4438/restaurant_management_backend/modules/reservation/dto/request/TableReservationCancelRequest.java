package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationCancelRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    @Size(max = 255, message = "CANCEL_REASON_INVALID_SIZE")
    String cancelReason;
}
