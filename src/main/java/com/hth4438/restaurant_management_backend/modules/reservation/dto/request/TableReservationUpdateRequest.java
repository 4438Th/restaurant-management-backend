package com.hth4438.restaurant_management_backend.modules.reservation.dto.request;

import com.hth4438.restaurant_management_backend.modules.order.dto.request.OrderItemCreateRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationUpdateRequest {
    String tableId;
    @Size(min = 2, max = 50, message = "USERNAME_SIZE_INVALID")
    String customerName;

    @Pattern(regexp = "^[0-9]{10}$", message = "PHONE_FORMAT_INVALID")
    String customerPhone;

    @Min(value = 1, message = "RESERVATION_GUEST_COUNT_TOO_LOW")
    Integer guestCount;

    @Future(message = "RESERVATION_TIME_INVALID")
    LocalDateTime reservationTime;

    @Size(max = 255, message = "NOTE_SIZE_INVALID")
    String note;

    @Valid
    List<OrderItemCreateRequest> preOrderItems;
}
