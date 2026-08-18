package com.hth4438.restaurant_management_backend.modules.reservation.entity;

import com.hth4438.restaurant_management_backend.common.constant.business.PaymentMethod;
import com.hth4438.restaurant_management_backend.common.constant.business.TableReservationStatus;
import com.hth4438.restaurant_management_backend.common.entity.AuditEntity;
import com.hth4438.restaurant_management_backend.modules.order.entity.Order;
import com.hth4438.restaurant_management_backend.modules.table.entity.Table;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "table_reservations")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableReservation extends AuditEntity {

    @Id
    @Builder.Default
    String id = java.util.UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    Table table;

    @Column(nullable = false)
    String customerName;

    @Column(nullable = false, length = 15)
    String customerPhone;

    @Column(nullable = false)
    Integer guestCount;

    @Column(nullable = false)
    LocalDateTime reservationTime;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false, length = 20)
    TableReservationStatus status = TableReservationStatus.PENDING;

    @Builder.Default
    @Column(precision = 12, scale = 2)
    BigDecimal depositAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false)
    Boolean isDepositPaid = false;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    PaymentMethod depositMethod;

    @Column
    LocalDateTime depositPaidAt;

    @Column(length = 100)
    String depositTransactionRef;

    @Column(length = 255)
    String note;

    @Column(length = 255)
    String cancelReason;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    Order preOrder;

    @Column(length = 36)
    String invoiceId;
}