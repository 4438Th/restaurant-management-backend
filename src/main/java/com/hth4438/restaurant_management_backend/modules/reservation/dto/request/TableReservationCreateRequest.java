package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    String tableId;

    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 2, max = 50, message = "USERNAME_SIZE_INVALID")
    String customerName;

    @NotBlank(message = "FIELD_REQUIRED")
    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String customerPhone;

    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "RESERVATION_GUEST_COUNT_TOO_LOW")
    Integer guestCount;

    @NotNull(message = "FIELD_REQUIRED")
    @Future(message = "RESERVATION_TIME_INVALID")
    LocalDateTime reservationTime;

    @Size(max = 255, message = "NOTE_SIZE_INVALID")
    String note;

    @Valid
    List<PreOrderItemRequest> preOrderItems;
}