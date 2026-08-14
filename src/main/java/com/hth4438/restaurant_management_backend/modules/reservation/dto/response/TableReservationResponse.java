package com.hth4438.restaurant_management_backend.modules.reservation.dto.response;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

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

    BigDecimal depositAmount;
    Boolean isDepositPaid;
    PaymentMethod depositMethod;
    LocalDateTime depositPaidAt;
    String depositTransactionRef;

    String note;
    String cancelReason;

    String preOrderId;
    List<PreOrderItemResponse> preOrderItems;

    Instant createdAt;
    String createdBy;
    Instant updatedAt;
    String updatedBy;
    Instant deletedAt;
    String deletedBy;
}