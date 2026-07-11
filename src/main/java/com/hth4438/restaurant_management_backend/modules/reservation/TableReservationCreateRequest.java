package com.hth4438.restaurant_management_backend.modules.reservation;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hth4438.restaurant_management_backend.common.constant.business.TableType;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationCreateRequest {
    @NotBlank(message = "FIELD_REQUIRED")
    String tableId;

    @NotBlank(message = "FIELD_REQUIRED")
    @Size(min = 2, max = 50, message = "USERNAME_INVALID_SIZE")
    String customerName;

    @NotBlank(message = "FIELD_REQUIRED")
    @Pattern(regexp = "^\\d{10}$", message = "PHONE_INVALID_FORMAT")
    String customerPhone;

    @NotNull(message = "FIELD_REQUIRED")
    @Min(value = 1, message = "GUEST_COUNT_INVALID")
    Integer guestCount;

    @NotNull(message = "FIELD_REQUIRED")
    @Future(message = "RESERVATION_TIME_INVALID")
    LocalDateTime reservationTime;

    @Size(max = 255, message = "NOTE_INVALID_SIZE")
    String note;
}
