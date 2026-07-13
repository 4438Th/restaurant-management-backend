package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationUpdateRequest {
    String tableId;
    @Size(min = 2, max = 50, message = "USERNAME_INVALID_SIZE")
    String customerName;

    @Pattern(regexp = "^\\d{10}$", message = "PHONE_INVALID_FORMAT")
    String customerPhone;

    @Min(value = 1, message = "GUEST_COUNT_INVALID")
    Integer guestCount;

    @Future(message = "RESERVATION_TIME_INVALID")
    LocalDateTime reservationTime;

    @Size(max = 255, message = "NOTE_INVALID_SIZE")
    String note;

    TableReservationStatus status;
}
