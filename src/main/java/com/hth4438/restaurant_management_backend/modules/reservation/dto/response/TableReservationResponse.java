package com.hth4438.restaurant_management_backend.modules.reservation.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservationResponse {
    String id;
    String tableId;
    String tableName;
    String tableArea;

    String customerName;
    String customerPhone;
    Integer guestCount;
    LocalDateTime reservationTime;
    TableReservationStatus status;
    String note;
    String cancelReason;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
    Instant deletedAt;
    String deletedBy;
}
